package com.kirege.jarvis

import org.junit.Assert.*
import org.junit.Test

class AgentManagerTest {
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
}
