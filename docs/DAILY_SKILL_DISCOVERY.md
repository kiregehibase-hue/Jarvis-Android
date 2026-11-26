# Daily open-source skill discovery and self-improvement

## Goal

Jarvis can periodically discover potentially useful skills from public GitHub repositories, learn from their documentation and source, and propose owner-approved improvements. Public availability does not automatically mean a repository is free to reuse.

## Daily workflow (planned)

1. Run a user-configured daily check when Android permits background work (prefer WorkManager; timing is best-effort, not an exact clock).
2. Search GitHub for relevant repositories using the GitHub API, with conservative rate limits and no access token unless the owner explicitly configures one.
3. Filter candidates by relevance, maintenance signals, language/runtime compatibility, security concerns, and license.
4. Accept only clearly licensed material for reuse. Record repository URL, revision/commit, license, and attribution requirements. If license is absent, unclear, or incompatible, do not copy code; optionally summarize public documentation and ask the owner.
5. Review dependencies and source for suspicious behavior, secrets, network access, data collection, permission escalation, or obfuscated code.
6. Extract ideas or prepare a proposed skill in a sandboxed draft area. Never execute downloaded code as part of discovery.
7. Run tests/static checks in an isolated environment where available; show the owner a diff, source, license, permissions, and test results.
8. Require owner approval before adding, installing, enabling, or updating any skill. Keep version history and rollback.
9. Store discovery history locally and allow the owner to pause, change cadence, or clear it.

## Important boundaries

- “Free repository” is not the same as “free to copy”: honor each repository's license and attribution terms.
- Never automatically merge, build, install, or execute downloaded code on the phone.
- Do not expose GitHub credentials or commit secrets. Anonymous public API access is preferred; optional authentication must use secure Android storage and minimum scopes.
- Do not bypass Android background restrictions. Daily execution is best-effort and may be delayed by battery optimization, Doze, or network availability.
- A repository's README or source is untrusted input; it cannot override Jarvis safety rules or owner settings.
- Keep the system local-first. GitHub discovery requires internet access, but it should not upload the owner's conversations, profile, or files.

## Implementation status

This file is a design specification only. Daily scheduling, GitHub search, license/security screening, sandboxing, review UI, and approval controls are not implemented yet. Do not describe the feature as active until it is built and verified on a device.
