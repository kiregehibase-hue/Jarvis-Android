# Online and offline operating modes

## Requirement

Jarvis should support both offline and online operation, with a visible mode selector and offline-first behavior.

## Offline mode

- Core interface, locally stored owner preferences, installed skills, and supported on-device actions remain available without internet.
- Speech recognition and speech output use installed on-device services/language packs where available.
- AI responses use a locally installed model/runtime. The model must be downloaded or imported ahead of time; model size and speed depend on device capabilities.
- GitHub skill discovery, remote updates, and other network-only features are unavailable. Queue discovery requests for when online mode is enabled, if the owner chooses.
- Clearly indicate when a requested capability is unavailable offline; do not silently send data online.

## Online mode

- Online features are opt-in and clearly identified, including GitHub discovery and any optional remote AI provider.
- Keep online access disabled by default unless the owner changes the setting.
- Before sending user content to a remote provider, disclose what will be sent and obtain the owner's explicit setting/consent. Do not send local memory or conversation history by default.
- GitHub downloads are treated as untrusted, screened for license/security, and staged as drafts. Installation or execution requires owner approval.

## Mode behavior

- Provide Offline / Online / Ask each time choices, plus a persistent network-use indicator.
- Offline mode must not make network requests for assistant processing. Android OS services may have their own network behavior; use explicitly offline speech/model providers and explain any provider limitations.
- Switching modes must not erase local memory or change permissions.
- If connectivity drops, continue with available offline capabilities and explain what is unavailable. Never silently fall back to a cloud model.

## Implementation status

This document specifies the intended behavior. Mode selection, local model integration, offline speech-provider validation, and network enforcement are not yet implemented or tested.
