package com.kirege.jarvis

/**
 * Local agent/task registry. This manages agent definitions and task state; it does not
 * execute code or call an LLM. Execution is delegated to a separately configured runner.
 */
class AgentManager {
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
        val status: TaskStatus = TaskStatus.QUEUED
    )

    private val agents = linkedMapOf<Long, Agent>()
    private val tasks = linkedMapOf<Long, Task>()
    private var nextAgentId = 1L
    private var nextTaskId = 1L

    @Synchronized
    fun createAgent(name: String, type: AgentType): Agent {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Agent name cannot be blank" }
        require(cleanName.length <= 60) { "Agent name must be 60 characters or fewer" }
        val agent = Agent(nextAgentId++, cleanName, type)
        agents[agent.id] = agent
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
        require(cleanTitle.isNotEmpty()) { "Task title cannot be blank" }
        require(cleanTitle.length <= 120) { "Task title must be 120 characters or fewer" }
        require(cleanInstructions.isNotEmpty()) { "Task instructions cannot be blank" }
        val task = Task(nextTaskId++, agent.id, cleanTitle, cleanInstructions)
        tasks[task.id] = task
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
        return updated
    }

    private fun allowedTransitions(status: TaskStatus): Set<TaskStatus> = when (status) {
        TaskStatus.QUEUED -> setOf(TaskStatus.RUNNING, TaskStatus.CANCELLED)
        TaskStatus.RUNNING -> setOf(TaskStatus.WAITING_FOR_APPROVAL, TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED)
        TaskStatus.WAITING_FOR_APPROVAL -> setOf(TaskStatus.RUNNING, TaskStatus.CANCELLED)
        TaskStatus.COMPLETED, TaskStatus.FAILED, TaskStatus.CANCELLED -> emptySet()
    }
}
