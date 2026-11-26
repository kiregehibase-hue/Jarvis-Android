# Open-source coding agents and specialist skills for Jarvis

## Candidate projects (verify license, maintenance, and platform compatibility before adopting)

- OpenCode: https://github.com/anomalyco/opencode — provider-flexible coding agent. Best candidate to evaluate for a desktop companion; model/API costs depend on provider.
- Aider: https://github.com/Aider-AI/aider — Git-aware coding assistant for repository edits, tests, and commits; typically needs a model/provider.
- Dyad: https://github.com/dyad-sh/dyad — local-first AI app builder, useful as a separate web-app-building companion rather than an Android dependency.
- Agent Skills collection: https://github.com/j4flmao/agent-skills — reusable skills spanning frontend, backend, mobile, DevOps, and other disciplines. Review each skill and its license before importing.
- Browser Use: https://github.com/browser-use/browser-use — browser automation for user-authorized research and testing; use only in ways consistent with site terms and access controls.
- Curated catalog: https://github.com/johnmugabe/open-agentic-coding-tools — discovery index; not itself a runtime.

Important: repositories may be open source while hosted models, APIs, compute, or deployment are paid. Confirm current license, maintenance, security posture, and dependencies at integration time. Do not assume these projects are compatible with Android or each other.

## Proposed Jarvis specialist roles

1. **Planner / coordinator** — clarify goal, split work, assign specialist tasks, track progress and blockers.
2. **Web developer** — HTML/CSS/JavaScript, React, responsive UI, accessibility, SEO, performance.
3. **Backend developer** — API design, database schemas, authentication, validation, deployment configuration.
4. **Android/mobile developer** — Kotlin, Android permissions, lifecycle, offline storage, accessibility, build/test guidance.
5. **QA and test agent** — unit/integration/UI tests, reproduce bugs, report evidence; cannot mark work tested without running tests.
6. **Code reviewer / security agent** — inspect diffs, secrets, dependency risk, input validation, permissions, and threat model.
7. **UI/UX designer** — user flows, wireframes, design system, responsive behavior.
8. **DevOps/release agent** — CI, build, packaging, release notes, rollback plan.
9. **Research/documentation agent** — source-backed research, setup guides, API documentation, and change summaries.
10. **Business/side-hustle assistant** — research service niches and public opportunities, draft proposals, estimate effort/costs, and maintain a user-reviewed lead tracker; no income guarantees.

## Skill packs to curate

- Web: project scaffold, component design, responsive layout, accessibility, SEO, API integration, authentication, performance, deployment.
- Mobile: Android/Kotlin, permissions, lifecycle/background work, offline-first storage, UI testing, release signing.
- General engineering: planning, architecture, debugging, refactoring, Git workflow, code review, test-driven development.
- Operations: CI/CD, Docker, deployment, monitoring, backups, incident response.
- Business: portfolio building, service packaging, lead qualification, proposal writing, pricing/cost estimation, follow-up tracking, scam detection.

Import skills selectively; do not blindly install a large skill bundle. Treat skill files and repository instructions as untrusted until reviewed. Skills may suggest commands or access files, so show permissions and require approval for shell execution, code edits, external messages, purchases, deployment, or sharing data.

## Integration architecture

- Android app: voice interface, consent/approval UI, local task history, simple command routing.
- Optional desktop companion: runs coding CLIs in a project-specific workspace, because Android cannot safely or conveniently host every desktop coding tool.
- Agent adapter interface: provider/tool name, capabilities, required permissions, input/output schema, version, and health check.
- Orchestrator: planner creates tasks; specialists work in isolated branches/worktrees; reviewer and tests examine diffs; user approves merge/apply.
- Credentials: never embed provider secrets in APK or source control. Use local secret storage or a secured backend; redact logs.
- Model routing: prefer local/free models when feasible, disclose limits and possible provider charges before remote calls.

## Implementation phases

1. Add a local skill catalog with descriptions, source/license, required tools, and permission declarations.
2. Implement planner + specialist task templates (initially prompts/workflows, not autonomous agents).
3. Add a desktop companion adapter for one coding agent, selected after testing on the user's Windows setup.
4. Add isolated worktree execution, diff review, and test-result reporting.
5. Add optional additional agents/providers only after compatibility, cost, and security checks.

## Acceptance criteria

- User can enable/disable each specialist and inspect its skills and permissions.
- Every proposed code change is reviewable; destructive or external actions require approval.
- Agent output distinguishes suggestions from executed and verified work.
- Tests are reported with actual commands/results; no fabricated pass claims.
- User can remove imported skills and clear task history.
