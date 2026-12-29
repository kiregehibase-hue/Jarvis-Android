package com.kirege.jarvis

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

/** User-controlled, text-only AI task runner. It does not access files or perform external actions. */
class AgentDashboardActivity : Activity() {
    private lateinit var manager: AgentManager
    private lateinit var persistence: SharedPreferencesAgentPersistence
    private lateinit var agentName: EditText
    private lateinit var agentType: Spinner
    private lateinit var agentPicker: Spinner
    private lateinit var taskTitle: EditText
    private lateinit var taskInstructions: EditText
    private lateinit var taskSummary: TextView
    private lateinit var taskOutput: TextView
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var agentIds: List<Long> = emptyList()
    @Volatile private var taskRunning = false
    @Volatile private var activeTaskId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        persistence = SharedPreferencesAgentPersistence(this)
        manager = AgentManager(persistence)
        if (persistence.hasUnreadableState) {
            Toast.makeText(this, "Saved agent data could not be read. Existing encrypted data is preserved; do not clear app storage.", Toast.LENGTH_LONG).show()
        }

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        page.addView(TextView(this).apply {
            text = "JARVIS AGENTS & TASKS"
            textSize = 23f
        })
        page.addView(TextView(this).apply {
            text = "Create local specialist profiles and queue tasks. Running a task sends its instructions to your configured AI provider. The runner is text-only: it cannot edit files, run commands, or publish anything."
            textSize = 14f
        })

        page.addView(section("Create specialist"))
        agentName = field("Agent name")
        agentType = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@AgentDashboardActivity,
                android.R.layout.simple_spinner_dropdown_item,
                AgentManager.AgentType.values().map { it.name.replace('_', ' ') }
            )
        }
        page.addView(agentName)
        page.addView(agentType)
        page.addView(Button(this).apply {
            text = "Create agent"
            setOnClickListener { createAgent() }
        })

        page.addView(section("Assign a task"))
        agentPicker = Spinner(this)
        taskTitle = field("Task title")
        taskInstructions = field("Task instructions").apply {
            minLines = 3
            gravity = android.view.Gravity.TOP
        }
        page.addView(agentPicker)
        page.addView(taskTitle)
        page.addView(taskInstructions)
        page.addView(Button(this).apply {
            text = "Add task to queue"
            setOnClickListener { assignTask() }
        })
        page.addView(Button(this).apply {
            text = "Run next queued task with AI"
            setOnClickListener { runNextTask() }
        })

        page.addView(section("Task history"))
        taskSummary = TextView(this).apply { textSize = 14f }
        taskOutput = TextView(this).apply { textSize = 15f }
        page.addView(taskSummary)
        page.addView(taskOutput)
        page.addView(Button(this).apply {
            text = "Clear finished task history"
            setOnClickListener {
                val removed = manager.clearFinishedTasks()
                refreshDashboard()
                Toast.makeText(this@AgentDashboardActivity, "Cleared $removed finished tasks.", Toast.LENGTH_SHORT).show()
            }
        })
        page.addView(Button(this).apply {
            text = "Refresh"
            setOnClickListener { refreshDashboard() }
        })
        page.addView(Button(this).apply {
            text = "Back"
            setOnClickListener { finish() }
        })

        setContentView(ScrollView(this).apply { addView(page) })
        refreshDashboard()
    }

    private fun createAgent() {
        try {
            val type = AgentManager.AgentType.values()[agentType.selectedItemPosition]
            val created = manager.createAgent(agentName.text.toString(), type)
            agentName.setText("")
            refreshDashboard()
            Toast.makeText(this, "Created ${created.name}.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, e.message ?: "Could not create agent.", Toast.LENGTH_LONG).show()
        }
    }

    private fun assignTask() {
        val position = agentPicker.selectedItemPosition
        if (position !in agentIds.indices) {
            Toast.makeText(this, "Create an agent first.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            val task = manager.assignTask(
                agentIds[position],
                taskTitle.text.toString(),
                taskInstructions.text.toString()
            )
            taskTitle.setText("")
            taskInstructions.setText("")
            refreshDashboard()
            Toast.makeText(this, "Task #${task.id} added to the queue.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, e.message ?: "Could not add task.", Toast.LENGTH_LONG).show()
        }
    }

    private fun runNextTask() {
        if (taskRunning) return
        val config = try { ApiConfigStore(this).load() } catch (_: Exception) { ApiConfig() }
        if (config.apiKey.isBlank()) {
            Toast.makeText(this, "Configure an API key in AI API Settings first.", Toast.LENGTH_LONG).show()
            return
        }
        val task = manager.listTasks().firstOrNull { it.status == AgentManager.TaskStatus.QUEUED }
        if (task == null) {
            Toast.makeText(this, "There are no queued tasks.", Toast.LENGTH_SHORT).show()
            return
        }
        val agent = manager.listAgents().firstOrNull { it.id == task.agentId }
        if (agent == null) {
            Toast.makeText(this, "The task's agent profile is missing.", Toast.LENGTH_LONG).show()
            return
        }
        taskRunning = true
        activeTaskId = task.id
        manager.updateTaskStatus(task.id, AgentManager.TaskStatus.RUNNING)
        refreshDashboard()
        taskOutput.text = "Running task #${task.id} with the configured provider…"
        val prompt = """
            You are Jarvis specialist agent "${agent.name}".
            Specialist type: ${agent.type.name}.
            Complete the following task using reasoning and text generation only.
            Do not claim to have accessed files, executed commands, browsed the web, sent messages,
            changed settings, or performed any external action.
            Task title: ${task.title}
            Task instructions:
            ${task.instructions}
            Return a useful, structured result and clearly state any assumptions or missing information.
        """.trimIndent()
        executor.execute {
            val answer = try {
                OpenAiCompatibleClient().chat(config, prompt)
            } catch (e: Exception) {
                "Task failed: ${e.message ?: "AI provider error."}"
            }
            mainHandler.post {
                taskRunning = false
                activeTaskId = null
                if (isFinishing || isDestroyed) return@post
                try {
                    if (answer.startsWith("Task failed:")) {
                        manager.updateTaskStatus(task.id, AgentManager.TaskStatus.FAILED)
                    } else {
                        manager.completeTask(task.id, answer.take(10_000))
                    }
                } catch (_: Exception) { }
                taskOutput.text = "Task #${task.id}\n$answer"
                refreshDashboard()
            }
        }
    }

    private fun refreshDashboard() {
        val agents = manager.listAgents()
        agentIds = agents.map { it.id }
        val names = agents.map { "${it.name} — ${it.type.name.replace('_', ' ')}" }
        agentPicker.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            names
        )
        val tasks = manager.listTasks()
        taskSummary.text = if (tasks.isEmpty()) {
            "No tasks yet."
        } else {
            tasks.asReversed().joinToString("\n\n") { task ->
                val agent = agents.firstOrNull { it.id == task.agentId }?.name ?: "Unknown agent"
                val result = task.result?.let { "\nResult: ${it.take(350)}" }.orEmpty()
                "#${task.id} · ${task.status} · $agent\n${task.title}$result"
            }
        }
    }

    private fun section(value: String) = TextView(this).apply {
        text = value
        textSize = 18f
        setPadding(0, 22, 0, 10)
    }

    private fun field(hintText: String) = EditText(this).apply {
        hint = hintText
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroy() {
        activeTaskId?.let { taskId ->
            try { manager.updateTaskStatus(taskId, AgentManager.TaskStatus.QUEUED) } catch (_: Exception) { }
        }
        activeTaskId = null
        executor.shutdownNow()
        super.onDestroy()
    }
}
