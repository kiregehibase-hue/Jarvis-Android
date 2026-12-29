package com.kirege.jarvis

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Stores non-secret agent/task metadata in app-private preferences. */
class SharedPreferencesAgentPersistence(context: Context) : AgentStatePersistence {
    private val preferences = context.getSharedPreferences("jarvis_agent_state", Context.MODE_PRIVATE)

    override fun load(): AgentManager.Snapshot {
        val raw = preferences.getString("snapshot", null) ?: return AgentManager.Snapshot()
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
            AgentManager.Snapshot()
        }
    }

    override fun save(snapshot: AgentManager.Snapshot) {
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
        preferences.edit().putString("snapshot", root.toString()).apply()
    }
}
