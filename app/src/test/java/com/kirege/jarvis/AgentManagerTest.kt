package com.kirege.jarvis

import org.junit.Assert.*
import org.junit.Test

class AgentManagerTest {
    private class TestPersistence : AgentStatePersistence {
        var snapshot = AgentManager.Snapshot()
        override fun load() = snapshot
        override fun save(snapshot: AgentManager.Snapshot) { this.snapshot = snapshot }
    }

    @Test fun createsSpecialistAndAssignsTask() {
        val manager = AgentManager()
        val agent = manager.createAgent("Web Builder", AgentManager.AgentType.WEB_DEVELOPER)
        val task = manager.assignTask(agent.id, "Build landing page", "Create responsive homepage")
        assertEquals(agent.id, task.agentId)
        assertEquals(AgentManager.TaskStatus.QUEUED, task.status)
        assertEquals(1, manager.listAgents().size)
        assertEquals(1, manager.listTasks().size)
    }

    @Test fun rejectsBlankAgentAndTask() {
        val manager = AgentManager()
        try { manager.createAgent("  ", AgentManager.AgentType.QA_TESTER); fail("Expected validation") }
        catch (_: IllegalArgumentException) { }
        val agent = manager.createAgent("QA", AgentManager.AgentType.QA_TESTER)
        try { manager.assignTask(agent.id, "", "run tests"); fail("Expected validation") }
        catch (_: IllegalArgumentException) { }
    }

    @Test fun validatesTaskStateTransitions() {
        val manager = AgentManager()
        val agent = manager.createAgent("Android", AgentManager.AgentType.ANDROID_DEVELOPER)
        val task = manager.assignTask(agent.id, "Fix build", "Inspect and fix build errors")
        assertEquals(AgentManager.TaskStatus.RUNNING,
            manager.updateTaskStatus(task.id, AgentManager.TaskStatus.RUNNING).status)
        assertEquals(AgentManager.TaskStatus.COMPLETED,
            manager.updateTaskStatus(task.id, AgentManager.TaskStatus.COMPLETED).status)
        try { manager.updateTaskStatus(task.id, AgentManager.TaskStatus.RUNNING); fail("Terminal task must not restart") }
        catch (_: IllegalArgumentException) { }
    }

    @Test fun rejectsUnknownAgent() {
        val manager = AgentManager()
        try { manager.assignTask(999, "Task", "Instructions"); fail("Expected missing agent") }
        catch (_: IllegalArgumentException) { }
    }

    @Test fun persistsAgentsTasksAndRestoresNextIds() {
        val persistence = TestPersistence()
        val first = AgentManager(persistence)
        val agent = first.createAgent("Researcher", AgentManager.AgentType.RESEARCHER)
        val task = first.assignTask(agent.id, "Compare options", "Prepare a factual comparison")

        val restored = AgentManager(persistence)
        assertEquals(listOf(agent), restored.listAgents())
        assertEquals(listOf(task), restored.listTasks())
        val nextAgent = restored.createAgent("QA", AgentManager.AgentType.QA_TESTER)
        val nextTask = restored.assignTask(nextAgent.id, "Review", "Review the result")
        assertTrue(nextAgent.id > agent.id)
        assertTrue(nextTask.id > task.id)
    }

    @Test fun restoresInterruptedRunningTaskToQueue() {
        val persistence = TestPersistence()
        val first = AgentManager(persistence)
        val agent = first.createAgent("Researcher", AgentManager.AgentType.RESEARCHER)
        val task = first.assignTask(agent.id, "Continue research", "Finish the comparison")
        first.updateTaskStatus(task.id, AgentManager.TaskStatus.RUNNING)

        val restored = AgentManager(persistence)
        assertEquals(AgentManager.TaskStatus.QUEUED, restored.listTasks().single().status)
        assertEquals(AgentManager.TaskStatus.QUEUED, persistence.snapshot.tasks.single().status)
    }

    @Test fun clearsOnlyFinishedTasks() {
        val manager = AgentManager()
        val agent = manager.createAgent("QA", AgentManager.AgentType.QA_TESTER)
        val completed = manager.assignTask(agent.id, "Completed", "Finished work")
        manager.updateTaskStatus(completed.id, AgentManager.TaskStatus.RUNNING)
        manager.completeTask(completed.id, "Done")
        val queued = manager.assignTask(agent.id, "Queued", "Pending work")

        assertEquals(1, manager.clearFinishedTasks())
        assertEquals(listOf(queued), manager.listTasks())
    }

    @Test fun completesRunningTaskWithStoredResult() {
        val manager = AgentManager()
        val agent = manager.createAgent("Researcher", AgentManager.AgentType.RESEARCHER)
        val task = manager.assignTask(agent.id, "Research", "Compare two options")
        manager.updateTaskStatus(task.id, AgentManager.TaskStatus.RUNNING)
        val completed = manager.completeTask(task.id, "Option A is better because...")
        assertEquals(AgentManager.TaskStatus.COMPLETED, completed.status)
        assertEquals("Option A is better because...", completed.result)
    }
}
