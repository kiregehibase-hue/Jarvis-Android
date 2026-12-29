# Jarvis Android

A privacy-first Android voice assistant with local command handling and optional user-configured AI API access.

## Current status

This repository is being built in stages. The app provides a local assistant interface, Android speech input where supported, Android text-to-speech, optional remote AI chat, and a persistent specialist/task dashboard. The current task runner is text-only and requires the user to tap Run; it does not yet access workspaces, edit files, execute commands, or run unattended coding agents. Speech recognition and voice availability depend on the speech services and language packs installed on your device; some Android providers may use network services.

## Master roadmap

The [Master Product Scope and Implementation Roadmap](docs/MASTER_PRODUCT_SCOPE_AND_IMPLEMENTATION_ROADMAP.md) consolidates requested capabilities: voice/phone assistant, coding agents for Android/web/backend, specialist skills and agent creation, a persistent Dots-like task agent, client prospecting and side-hustle support, media tools, optional cloud storage, and safe self-improvement. It distinguishes planned features from implemented and tested features.

## Beginner setup

New to Android development? Follow the [Beginner Setup & Troubleshooting Guide](docs/BEGINNER_SETUP_AND_TROUBLESHOOTING.md) for Windows setup, connecting your phone, running the starter app, checking GitHub Actions, and resolving common errors by stage.

## Voice commands and task dashboard

The current local voice commands include web search, Wi-Fi/Bluetooth/phone settings, camera, calendar, contacts, navigation, alarm, and timer. The call and text commands open the Android dialer or message composer only; Jarvis does not place calls or send messages automatically.

Open **Agents & Tasks** to create local specialist profiles and persistent task records. You can explicitly run the next queued text-only task through your configured provider. This does not yet give the agent repository/file access, terminal execution, web browsing, or unattended background operation.

## Optional AI API configuration

Jarvis supports local command handling without a key and three common remote API formats. Open **AI API Settings** and configure the provider's HTTPS base URL, model name, protocol, and API key:
- `openai`: OpenAI-compatible Chat Completions using Bearer authentication.
- `anthropic`: Anthropic Messages API using `x-api-key` and the required version header.
- `gemini`: Google Gemini generateContent API using the `x-goog-api-key` header.

A connection-test action sends a short test prompt. Provider model names, endpoints, availability, limits, and charges remain controlled by the provider. This is not universal support for every API: custom protocols, OAuth, special signing, or proprietary request formats require another adapter.

API keys are encrypted using Android Keystore AES-GCM and stored in app-private preferences. Agent profiles, task instructions, statuses, and text results are encrypted with a separate Android Keystore AES-GCM key and stored in app-private preferences. They are not committed to the repository. Prompts are sent to the selected provider when remote mode is used; review the provider's privacy and retention terms.

## Security and privacy

- Android cleartext network traffic is disabled; cloud API endpoints must use HTTPS.
- API keys are encrypted with an Android Keystore AES-GCM key and stored in app-private preferences.
- API keys are not included in repository source or intentionally written to logs.
- API redirects are not followed, reducing the risk of forwarding credentials to another host.
- Android app backup is disabled to avoid exporting app-held credentials.
- GitHub Actions use read-only repository permissions by default; third-party actions are pinned to commit SHAs in build workflows.
- CodeQL, dependency review, Dependabot updates, and OpenSSF Scorecard workflows are included. Their results depend on GitHub Actions and repository security-feature availability.
- API requests send the user's prompt to the configured provider; review that provider's privacy and retention terms.
- Android speech recognition may be handled by the device's selected recognition service. Review its settings and use an offline language pack/provider for fully offline recognition.
- Review Android permissions before enabling microphone or other device actions.

See [SECURITY.md](SECURITY.md) for vulnerability reporting and credential-handling guidance.

Before release, complete the [Physical Device Acceptance Checklist](docs/DEVICE_TEST_CHECKLIST.md) and follow the [release signing guide](docs/RELEASE_SIGNING.md). CI release APKs are unsigned.\n\n## Build\n
Open this project in Android Studio, allow Gradle sync, then run the `app` configuration on an Android device or emulator. The project targets a modern Android SDK; Android Studio may prompt you to install the required SDK components.

## Safety

Jarvis should ask for confirmation before sensitive actions such as sending messages, making calls, deleting files, changing security settings, or sharing location. Device-control features will be added incrementally and documented with their required permissions.

## Current agent/task limitations\n\nThe Agents & Tasks screen persists specialist profiles and task state across app restarts. A user can explicitly run the next queued task through the configured AI provider and store its text result. This is not yet a tool-using coding agent: it cannot inspect or change a repository, run tests, browse, deploy, or perform external actions. Those capabilities require a separately secured companion/runner integration.\n\n## Planned features

The [Self-improvement and Side-Hustle Assistant](docs/SELF_IMPROVEMENT_AND_SIDE_HUSTLE.md) specification describes a user-approved improvement workflow and a side-hustle planner. It is a design document, not implemented functionality.


CI builds debug and unsigned release APKs and runs unit tests. The release APK must be signed by the owner before distribution.
