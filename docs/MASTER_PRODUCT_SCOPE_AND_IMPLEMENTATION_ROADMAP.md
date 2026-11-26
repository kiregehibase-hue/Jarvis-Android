# Jarvis — Master Product Scope and Implementation Roadmap

This document consolidates the requirements expressed for Jarvis across the project conversation. It is a product plan, not a claim that every feature is implemented.

## Product direction

A private, voice-first Android assistant with a Windows companion for development and long-running tasks. It should support local-first operation where practical, offer opt-in remote AI services, and keep the user in control of consequential actions.

## Requested capabilities

### Voice and phone assistant
- Voice input and spoken responses; configurable wake phrase/background listening only with clear Android permission, battery, and foreground-service behavior.
- Android actions through supported intents/APIs, with confirmation for sensitive actions.
- Open-source speech recognition options, including Whisper-family integrations where device resources permit; offline fallback where supported.

### Coding and project agents
- A coding-agent adapter architecture. Evaluate OpenCode, Aider, OpenHands, and Claude Code as separate tools; verify each project's license, model/provider requirements, and execution environment before integration.
- A coordinator that can create/configure specialist agents for web development, Android/mobile development, backend/API work, UI/UX, testing/QA, debugging, security review, DevOps/deployment, research, and documentation.
- Agents should operate on an explicitly selected workspace/repository, show diffs and command plans, run tests in a controlled environment, and support rollback. No silent self-modifying code.
- Build websites, web apps, Android apps, and supporting services. A Windows companion is the intended host for desktop coding tools; Android is the control surface.

### Persistent Dots-like agent
- User-created task agents with names, goals, skills, memory scoped to projects, schedules/queues, progress logs, and pause/resume controls.
- Background/long-running work must respect OS limits and require explicit setup; do not promise uninterrupted operation on Android.
- The feature is an independent design inspired by persistent agents, not an implementation or representation of OpenAI Dots.

### Business and side-hustle assistance
- Find potential website/app clients using permitted public search, approved APIs, or user-provided lists.
- Store prospect name, public business contact/source, observed website opportunity, qualification notes, and follow-up state.
- Draft tailored proposals, website scopes, estimates, portfolio materials, and outreach; research other legitimate side-hustle opportunities and track costs, time, and outcomes.
- Do not scrape against platform terms, spam, fabricate credentials/results, guarantee income, or send messages/publish/buy/subscribe/invest/transfer without explicit user approval.

### Media and creative tools
- Research open-source or accessible options for image/video generation, editing, enhancement, and audio tools.
- Keep generation/editing providers modular; disclose hardware, licensing, service, and usage-limit requirements. Remote processing is opt-in.

### Cloud, privacy, and storage
- Local-first settings and data wherever feasible.
- Optional cloud model/media storage with clear consent, encryption before upload where feasible, device/user-controlled key handling, retention/deletion controls, and disclosure that metadata/provider processing may remain.
- Never embed private API keys in the Android app or repository; use local secret storage or a secured backend.

### Safe self-improvement
- Collect only opt-in diagnostics; propose improvements with rationale and risk.
- Validate changes in an isolated workspace, run tests, present diffs, require approval to apply, and provide versioning/rollback.
- No autonomous privilege escalation, secret collection, or unapproved external actions.

## Implementation sequence

1. **Reliable foundation:** Gradle wrapper, reproducible build, CI, unit tests, permissions/lifecycle/error handling, beginner setup guide.
2. **Android assistant core:** command router, voice UI, supported safe Android intents, settings and privacy controls.
3. **Windows companion:** workspace selection, local agent process adapter, task queue, logs, diff/approval/rollback interface.
4. **First coding agent:** integrate and test one provider/tool end-to-end; keep provider/model selection configurable. Do not claim “free” unless both software and model access are free for the user's chosen setup.
5. **Specialist skills and agent creation:** validated skill manifests, constrained tool permissions, agent templates, project-scoped memory, task scheduling and pause/resume.
6. **Web/app development workflows:** scaffold, edit, test, preview, package, and deploy with explicit approval at external/deployment boundaries.
7. **Client prospecting and side-hustle planner:** approved search sources, lead tracker, opportunity scoring, proposal/outreach drafts, user-approved actions.
8. **Speech, media, and cloud extensions:** evaluate hardware, licenses, privacy, and costs; add opt-in integrations.
9. **Hardening:** device tests, accessibility, battery/network behavior, threat review, recovery and rollback.

## Definition of done for each feature

- Code exists in the repository and is linked from the README.
- Automated tests cover core behavior and failure cases.
- CI/build result is checked and reported accurately.
- Manual Android/Windows/device tests are documented separately.
- Required permissions, costs, licenses, limitations, and setup steps are disclosed.
- No feature is described as functional merely because it appears in a plan.

## Current status

The repository already contains a basic Android speech/response prototype, a command router and unit-test source, CI configuration, and several feature design documents. The repository history/context does not establish that the Android build, unit tests, or device tests have passed. The next priority is a reproducible build and a working Windows coding-agent companion, followed by one end-to-end agent integration.
