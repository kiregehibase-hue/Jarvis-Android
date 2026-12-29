package com.kirege.jarvis

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.net.URL
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class ApiConfig(
    val baseUrl: String = "https://api.openai.com/v1",
    val model: String = "gpt-4o-mini",
    val apiKey: String = "",
    val protocol: String = "openai"
)

class ApiConfigStore(context: Context) {
    private val prefs = context.getSharedPreferences("jarvis_api_config", Context.MODE_PRIVATE)
    private val keyAlias = "jarvis_api_key_aes_gcm"

    fun load(): ApiConfig = ApiConfig(
        baseUrl = prefs.getString("base_url", "https://api.openai.com/v1") ?: "https://api.openai.com/v1",
        model = prefs.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini",
        apiKey = decrypt(prefs.getString("api_key_ciphertext", null)),
        protocol = prefs.getString("protocol", "openai") ?: "openai"
    )

    fun save(baseUrl: String, model: String, apiKey: String, protocol: String = "openai") {
        val parsedUrl = try { URL(baseUrl.trim()) } catch (_: Exception) { throw IllegalArgumentException("Enter a valid HTTPS API base URL.") }
        require(parsedUrl.protocol.equals("https", ignoreCase = true) && !parsedUrl.host.isNullOrBlank() && parsedUrl.userInfo == null && parsedUrl.query == null && parsedUrl.ref == null) { "Use a valid HTTPS API base URL without embedded credentials, query strings, or fragments." }
        require(model.isNotBlank()) { "Model name cannot be blank." }
        require(protocol.trim().lowercase() in setOf("openai", "anthropic", "gemini")) {
            "API format must be openai, anthropic, or gemini."
        }
        val editor = prefs.edit()
            .putString("base_url", baseUrl.trim().trimEnd('/'))
            .putString("model", model.trim())
            .putString("protocol", protocol.trim().lowercase())
        if (apiKey.isNotBlank()) editor.putString("api_key_ciphertext", encrypt(apiKey.trim()))
        editor.apply()
    }

    fun clearApiKey() {
        prefs.edit().remove("api_key_ciphertext").apply()
    }

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = store.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing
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
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String?): String {
        if (encoded.isNullOrBlank()) return ""
        return try {
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            val iv = payload.copyOfRange(0, 12)
            val encrypted = payload.copyOfRange(12, payload.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }
}
