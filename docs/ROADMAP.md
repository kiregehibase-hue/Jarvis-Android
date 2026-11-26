# Jarvis Android — feature roadmap

This project is intended to prioritize on-device processing and user-controlled permissions.

## Planned components

1. **Core assistant** — command routing, conversation state, settings, and a clear offline/online status indicator.
2. **On-device AI** — pluggable local language-model runtime; model files are downloaded/imported by the user and remain on-device. Model choice depends on device RAM, storage, and CPU/GPU support.
3. **Speech** — speech-to-text and text-to-speech provider interfaces, with offline providers preferred. Android's default speech service is not guaranteed to be offline.
4. **Phone actions** — supported Android intents and APIs for launching apps, alarms/timers, media controls, and settings shortcuts. Actions that Android restricts or that affect other people/data require explicit confirmation.
5. **Memory** — opt-in local conversation/preferences store, clear/delete controls, and no cloud sync by default.
6. **Permissions and safety** — request permissions only when needed; confirmation before sending messages, placing calls, deleting/changing data, or sharing location. No hidden recording or accessibility-based unrestricted control.
7. **Testing and release** — unit tests, build workflow, debug APK instructions, and device compatibility notes.

## Android platform limits

An ordinary Android app cannot silently control the entire phone. Some actions require user interaction, system roles, explicit permissions, or are unavailable to third-party apps. Accessibility services must be opt-in, visible, and limited to legitimate accessibility needs. Always-on wake-word listening can affect battery and may require a foreground service and microphone disclosure.

## Privacy target

No cloud API or telemetry by default. Any optional network feature must be clearly disclosed, disabled by default, and separately configurable. Never commit API keys, model files, personal data, or signing keys.

## Delivery approach

Implement and validate in small buildable increments: project/build baseline, local assistant interface, speech providers, local model integration, then approved Android actions. A successful GitHub commit does not mean the app has been built or tested on a physical device; report verification separately.
