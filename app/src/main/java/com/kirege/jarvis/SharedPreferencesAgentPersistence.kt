package com.kirege.jarvis

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.json.JSONArray
import org.json.JSONObject

/** Encrypts agent/task state with an Android Keystore key before storing it in app-private preferences. */
class SharedPreferencesAgentPersistence(context: Context) : AgentStatePersistence {
    private val preferences = context.getSharedPreferences("jarvis_agent_state", Context.MODE_PRIVATE)
    private val keyAlias = "jarvis_agent_state_aes_gcm"
    var hasUnreadableState: Boolean = false
        private set

    override fun load(): AgentManager.Snapshot {
        val encrypted = preferences.getString("snapshot_ciphertext", null) ?: return AgentManager.Snapshot()
        val raw = try { decrypt(encrypted) } catch (_: Exception) {
            hasUnreadableState = true
            return AgentManager.Snapshot()
        }
        return try {
            val root = JSONObject(raw)
            val agents = mutableListOf<AgentManager.Agent>()
            val agentArray = root.optJSONArray("agents") ?: JSONArray()
            for (index in 0 until agentArray.length()) {
                val item = agentArray.optJSONObject(index) ?: continue
                val agent = try {
                    AgentManager.Agent(
                        id = item.getLong("id"),
                        name = item.getString("name"),
                        type = AgentManager.AgentType.valueOf(item.getString("type")),
                        enabled = item.optBoolean("enabled", true)
                    )
                } catch (_: Exception) { null }
                if (agent != null && agent.id > 0 && agent.name.isNotBlank()) agents.add(agent)
            }
            val agentIds = agents.map { it.id }.toSet()
            val tasks = mutableListOf<AgentManager.Task>()
            val taskArray = root.optJSONArray("tasks") ?: JSONArray()
            for (index in 0 until taskArray.length()) {
                val item = taskArray.optJSONObject(index) ?: continue
                val task = try {
                    AgentManager.Task(
                        id = item.getLong("id"),
                        agentId = item.getLong("agentId"),
                        title = item.getString("title"),
                        instructions = item.getString("instructions"),
                        status = AgentManager.TaskStatus.valueOf(item.getString("status")),
                        result = item.optString("result").takeIf { it.isNotBlank() }
                    )
                } catch (_: Exception) { null }
                if (task != null && task.id > 0 && task.agentId in agentIds &&
                    task.title.isNotBlank() && task.instructions.isNotBlank()
                ) tasks.add(task)
            }
            AgentManager.Snapshot(agents, tasks)
        } catch (_: Exception) {
            hasUnreadableState = true
            AgentManager.Snapshot()
        }
    }

    override fun save(snapshot: AgentManager.Snapshot) {
        check(!hasUnreadableState) {
            "Saved agent data could not be decrypted or read. Existing data is being preserved; do not clear app storage unless you accept losing it."
        }
        val root = JSONObject()
        val agents = JSONArray()
        snapshot.agents.forEach { agent ->
            agents.put(JSONObject()
                .put("id", agent.id)
                .put("name", agent.name)
                .put("type", agent.type.name)
                .put("enabled", agent.enabled))
        }
        val tasks = JSONArray()
        snapshot.tasks.forEach { task ->
            val item = JSONObject()
                .put("id", task.id)
                .put("agentId", task.agentId)
                .put("title", task.title)
                .put("instructions", task.instructions)
                .put("status", task.status.name)
            task.result?.let { item.put("result", it) }
            tasks.put(item)
        }
        root.put("agents", agents)
        root.put("tasks", tasks)
        check(preferences.edit().putString("snapshot_ciphertext", encrypt(root.toString())).commit()) {
            "Could not persist encrypted agent state."
        }
    }

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(keyAlias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(keyAlias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val ciphertext = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + ciphertext, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val payload = Base64.decode(encoded, Base64.NO_WRAP)
        require(payload.size > 12) { "Invalid encrypted agent state." }
        val iv = payload.copyOfRange(0, 12)
        val ciphertext = payload.copyOfRange(12, payload.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }
}
