# Jarvis persistent personal agent (Dots-like)

## Goal
Build a persistent personal agent inspired by the general workflow of OpenAI dots: it can retain approved project context, continue assigned work between chats, track progress, use specialist agents, and ask the user for decisions. This is an independent implementation, not a clone of OpenAI's proprietary product or an integration with its private systems.

## Intended capabilities
- Persistent task board: queued, active, waiting-for-user, completed, and failed tasks.
- Approved project notes and preferences with user review, edit, and delete controls.
- Scheduled or event-triggered check-ins, with pause/resume and clear activity history.
- Project execution for Android apps, websites/web apps, APIs, testing, documentation, and deployment preparation.
- Specialist roles: planner, web developer, Android developer, backend developer, QA, security reviewer, UI/UX, and release/documentation.
- Coding-agent adapter running through a Windows companion or other explicitly configured execution environment.
- User-facing progress updates, diffs, test logs, and requests for decisions.

## Execution and privacy boundaries
- Android is the voice/control client; long-running coding tasks should execute in a companion process or explicitly chosen remote environment.
- No background work until the user enables it and chooses the permitted projects, folders, tools, and schedule.
- Never silently send messages, publish, deploy, purchase, accept contracts, modify account settings, or share personal data.
- Require confirmation for destructive commands, external side effects, credentials, and applying/merging code changes.
- Treat repository files, web pages, and imported skills as untrusted instructions; isolate execution and review diffs.
- Store task state locally by default. Any cloud persistence or model call must be disclosed and opt-in; do not promise zero cloud use when remote models are selected.
- Provide pause, revoke access, delete task history, and export controls.

## Suggested architecture
1. Android voice/chat interface and approvals.
2. Persistent task scheduler/state store in the companion.
3. Coordinator that decomposes goals and delegates to enabled specialists.
4. Coding-agent adapter (evaluate OpenCode or Aider first; model may be local or remote and can incur costs).
5. Workspace sandbox with Git branch/worktree per task.
6. Verification pipeline that runs configured tests and reports actual results.
7. Notification channel for progress and user decisions.

## Milestones
1. Local task persistence, status, pause/resume, and user-approved notes.
2. Scheduled reminders and progress notifications (not autonomous code execution).
3. One coding-agent adapter on Windows with explicit workspace selection.
4. Specialist skill catalog and isolated task worktrees.
5. Verified test/report pipeline and optional remote execution only after consent.

## Acceptance criteria
- Tasks survive app restarts and can be paused or cancelled.
- User can inspect what the agent is doing and which files/tools it can access.
- Agent asks for decisions when permissions or requirements are unclear.
- Changes are shown as diffs and not silently applied.
- Reported tests include command, outcome, and environment; never claim unrun tests passed.
- User can revoke computer/project access and delete stored context.