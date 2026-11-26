# Coding-agent support and website-client prospecting

## Correct product ownership
- OpenAI Codex is maintained at https://github.com/openai/codex.
- Anthropic's comparable coding agent is Claude Code: https://github.com/anthropics/claude-code.
- These are separate products. Jarvis must not label Codex as an Anthropic project.

## Integration approach
Do not copy either full repository into the Android app. They are standalone coding agents, not drop-in Android libraries. The Android app can provide a guarded handoff to a separately installed desktop coding agent or a future authenticated backend/API adapter. Any code-editing action must show the target repository, proposed changes, and require user approval before execution. Never expose API keys in the APK or logs.

## Website-client prospecting workflow
1. User chooses a service offer (for example, landing page, business website, redesign, maintenance) and target geography/industry.
2. Search public business listings and websites using permitted search/provider APIs or user-supplied URLs. Do not bypass login, CAPTCHA, access controls, robots restrictions, or platform terms; do not bulk scrape Google or social platforms.
3. Build a lead record with business name, public website/source URL, observed website gap, public business contact channel, date/source, and confidence. Avoid collecting sensitive personal data.
4. Rank leads by fit and explain why; let the user review and remove records.
5. Draft a genuinely personalized proposal, website audit, and outreach message. Keep outreach as a draft until the user approves each send; respect opt-outs and applicable anti-spam/privacy laws.
6. Track status, follow-up date, quoted price, costs, and outcome. Do not promise earnings or fabricate reviews, portfolio work, or credentials.

## Other side-hustle support
Jarvis may help research freelance marketplaces and public project opportunities, prepare proposals, estimate time/costs, build a portfolio, and track applications. It must not automate platform actions that violate terms, impersonate the user, pay fees, accept contracts, or send messages without explicit approval. Warn about upfront-fee scams and distinguish revenue from profit.

## Privacy and safety
- Lead discovery is opt-in; show the source and collection date.
- Store lead data locally by default; cloud sync requires clear consent and secure transport.
- Provide export and delete controls, retention settings, and opt-out suppression.
- Use official APIs or manual/user-directed browsing where available; verify current platform terms before implementation.

## Staged implementation
- Stage 1: local lead tracker, service profile, scoring rubric, proposal/outreach drafts, and follow-up reminders.
- Stage 2: user-triggered search through approved search APIs; source-linked lead review.
- Stage 3: optional CRM/export integrations and user-approved outreach integrations.
- Stage 4: coding-agent handoff/adapter after deciding whether the target is Codex, Claude Code, or another provider and whether Jarvis runs on Android alone or with a desktop companion.

## Acceptance checks
- Every lead has a source and observed reason for fit.
- No automated outreach occurs without per-action approval.
- No credentials are embedded in the app.
- User can inspect, export, and delete lead records.
- Earnings are never guaranteed; costs and uncertainty are shown.