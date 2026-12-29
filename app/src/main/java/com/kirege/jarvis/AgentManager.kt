package com.kirege.jarvis

/**
 * Local agent/task registry. Tasks can be persisted, but they are not executed by this
 * registry. A configured runner must explicitly perform a task and report its result.
 */
class AgentManager(private val persistence: AgentStatePersistence? = null) {
    enum class AgentType { WEB_DEVELOPER, ANDROID_DEVELOPER, BACKEND_DEVELOPER, QA_TESTER, RESEARCHER }
    enum class TaskStatus { QUEUED, RUNNING, WAITING_FOR_APPROVAL, COMPLETED, FAILED, CANCELLED }

    data class Agent(
        val id: Long,
        val name: String,
        val type: AgentType,
        val enabled: Boolean = true
    )

    data class Task(
        val id: Long,
        val agentId: Long,
        val title: String,
        val instructions: String,
        val status: TaskStatus = TaskStatus.QUEUED,
        val result: String? = null
    )

    data class Snapshot(
        val agents: List<Agent> = emptyList(),
        val tasks: List<Task> = emptyList()
    )

    private val agents = linkedMapOf<Long, Agent>()
    private val tasks = linkedMapOf<Long, Task>()
    private var nextAgentId = 1L
    private var nextTaskId = 1L

    init {
        val saved = persistence?.load() ?: Snapshot()
        saved.agents.forEach { agents[it.id] = it }
        var recoveredInterruptedTask = false
        saved.tasks.filter { it.agentId in agents }.forEach { savedTask ->
            val task = if (savedTask.status == TaskStatus.RUNNING) {
                recoveredInterruptedTask = true
                savedTask.copy(status = TaskStatus.QUEUED)
            } else savedTask
            tasks[task.id] = task
        }
        nextAgentId = (agents.keys.maxOrNull() ?: 0L) + 1L
        nextTaskId = (tasks.keys.maxOrNull() ?: 0L) + 1L
        if (recoveredInterruptedTask) persist()
    }

    @Synchronized
    fun createAgent(name: String, type: AgentType): Agent {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Agent name cannot be blank" }
        require(cleanName.length <= 60) { "Agent name must be 60 characters or fewer" }
        val agent = Agent(nextAgentId++, cleanName, type)
        agents[agent.id] = agent
        persist()
        return agent
    }

    @Synchronized
    fun listAgents(): List<Agent> = agents.values.toList()

    @Synchronized
    fun assignTask(agentId: Long, title: String, instructions: String): Task {
        val agent = agents[agentId] ?: throw IllegalArgumentException("Agent not found")
        require(agent.enabled) { "Agent is disabled" }
        val cleanTitle = title.trim()
        val cleanInstructions = instructions.trim()
        require(tasks.size < MAX_TASKS) { "Task history is full. Clear finished tasks before adding more." }
        require(cleanTitle.isNotEmpty()) { "Task title cannot be blank" }
        require(cleanTitle.length <= 120) { "Task title must be 120 characters or fewer" }
        require(cleanInstructions.isNotEmpty()) { "Task instructions cannot be blank" }
        require(cleanInstructions.length <= MAX_INSTRUCTIONS_CHARS) { "Task instructions must be 10,000 characters or fewer" }
        val task = Task(nextTaskId++, agent.id, cleanTitle, cleanInstructions)
        tasks[task.id] = task
        persist()
        return task
    }

    @Synchronized
    fun listTasks(): List<Task> = tasks.values.toList()

    @Synchronized
    fun updateTaskStatus(taskId: Long, status: TaskStatus): Task {
        val current = tasks[taskId] ?: throw IllegalArgumentException("Task not found")
        require(status in allowedTransitions(current.status)) {
            "Invalid task transition: ${current.status} -> $status"
        }
        val updated = current.copy(status = status)
        tasks[taskId] = updated
        persist()
        return updated
    }

    @Synchronized
    fun completeTask(taskId: Long, result: String): Task {
        val current = tasks[taskId] ?: throw IllegalArgumentException("Task not found")
        require(current.status == TaskStatus.RUNNING) { "Only a running task can be completed" }
        val cleanResult = result.trim()
        require(cleanResult.isNotEmpty()) { "Task result cannot be blank" }
        require(cleanResult.length <= MAX_RESULT_CHARS) { "Task result is too large" }
        val updated = current.copy(status = TaskStatus.COMPLETED, result = cleanResult)
        tasks[taskId] = updated
        persist()
        return updated
    }

    @Synchronized
    fun clearFinishedTasks(): Int {
        val before = tasks.size
        tasks.entries.removeAll { (_, task) ->
            task.status == TaskStatus.COMPLETED ||
                task.status == TaskStatus.FAILED ||
                task.status == TaskStatus.CANCELLED
        }
        val removed = before - tasks.size
        if (removed > 0) persist()
        return removed
    }

    private fun persist() {
        persistence?.save(Snapshot(agents.values.toList(), tasks.values.toList()))
    }

    private fun allowedTransitions(status: TaskStatus): Set<TaskStatus> = when (status) {
        TaskStatus.QUEUED -> setOf(TaskStatus.RUNNING, TaskStatus.CANCELLED)
        TaskStatus.RUNNING -> setOf(TaskStatus.QUEUED, TaskStatus.WAITING_FOR_APPROVAL, TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED)
        TaskStatus.WAITING_FOR_APPROVAL -> setOf(TaskStatus.RUNNING, TaskStatus.CANCELLED)
        TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED -> emptySet()
    }

    companion object {
        private const val MAX_TASKS = 50
        private const val MAX_INSTRUCTIONS_CHARS = 10_000
        private const val MAX_RESULT_CHARS = 50_000
    }
}

interface AgentStatePersistence {
    fun load(): AgentManager.Snapshot
    fun save(snapshot: AgentManager.Snapshot)
}
