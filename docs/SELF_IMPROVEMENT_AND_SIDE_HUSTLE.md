# Self-improvement and Side-Hustle Assistant

## Status
Design specification only. This capability is not implemented yet and does not guarantee earnings or autonomous improvement.

## Self-improvement loop
1. Collect opt-in, minimal diagnostics: crashes, command failures, latency, and user corrections. Keep raw voice/audio off by default.
2. Summarize recurring issues locally; let the user inspect and delete diagnostics.
3. Propose a specific change, explain its benefit, risks, permissions, data use, and expected resource cost.
4. Run tests in an isolated build/test environment. Never let the assistant rewrite and silently install its own production code.
5. Require user approval before applying code, changing permissions, enabling a new integration, or sending data to a service.
6. Keep versioned changes and a rollback path. Do not treat model output or downloaded skills as trusted instructions.

## Side-hustle planner
The assistant may help the user explore legitimate income opportunities by:
- Asking about skills, available time, budget, equipment, and preferred work.
- Suggesting realistic options such as freelancing, tutoring, digital services, content production, or small business tasks.
- Helping research demand, compare costs/fees, estimate time and break-even scenarios, draft listings/proposals, and organize a work plan.
- Tracking user-entered leads, tasks, expenses, and revenue, with user control over storage and export.
- Using online research or AI services only when enabled, and identifying assumptions and uncertainty.

## Required safeguards
- No promise of guaranteed, passive, or specific earnings.
- No autonomous purchases, paid subscriptions, investments, trades, borrowing, or transfers.
- Never create accounts, accept contracts, publish listings, send proposals/messages, or disclose personal information without explicit confirmation for that action.
- Warn about upfront-fee scams, fake jobs, pyramid schemes, suspicious payment requests, and requests to receive/forward money.
- Show gross revenue separately from expenses, platform fees, taxes, and net profit; label estimates as estimates.
- Do not fabricate credentials, reviews, work samples, or client results.
- Keep credentials and payment details out of assistant memory and logs.

## Suggested implementation stages
1. Local opportunity planner and editable checklist (no external actions).
2. User-approved web research and draft generation.
3. Optional integrations for task tracking or marketplace workflows, with per-action confirmation.
4. Metrics dashboard based only on user-approved records.

## Acceptance tests
- A user can decline an idea and delete planner data.
- Estimates display assumptions and are not presented as guaranteed income.
- External messages, publishing, purchases, and account changes require confirmation.
- No secret or payment credential is written to logs or cloud archive.
- Self-improvement proposals cannot merge, install, or change permissions without user approval.
