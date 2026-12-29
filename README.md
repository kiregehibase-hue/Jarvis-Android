# Jarvis Android

A privacy-first Android voice assistant with local command handling and optional user-configured AI API access.

## Current status

This repository is being built in stages. The starter app provides a local assistant interface, Android speech input where supported, and Android text-to-speech. Speech recognition and voice availability depend on the speech services and language packs installed on your device; some Android providers may use network services.

## Master roadmap

The [Master Product Scope and Implementation Roadmap](docs/MASTER_PRODUCT_SCOPE_AND_IMPLEMENTATION_ROADMAP.md) consolidates requested capabilities: voice/phone assistant, coding agents for Android/web/backend, specialist skills and agent creation, a persistent Dots-like task agent, client prospecting and side-hustle support, media tools, optional cloud storage, and safe self-improvement. It distinguishes planned features from implemented and tested features.

## Beginner setup

New to Android development? Follow the [Beginner Setup & Troubleshooting Guide](docs/BEGINNER_SETUP_AND_TROUBLESHOOTING.md) for Windows setup, connecting your phone, running the starter app, checking GitHub Actions, and resolving common errors by stage.

## Optional AI API configuration

Jarvis supports local command handling without a key and three common remote API formats. Open **AI API Settings** and configure the provider's HTTPS base URL, model name, protocol, and API key:
- `openai`: OpenAI-compatible Chat Completions using Bearer authentication.
- `anthropic`: Anthropic Messages API using `x-api-key` and the required version header.
- `gemini`: Google Gemini generateContent API using the `x-goog-api-key` header.

A connection-test action sends a short test prompt. Provider model names, endpoints, availability, limits, and charges remain controlled by the provider. This is not universal support for every API: custom protocols, OAuth, special signing, or proprietary request formats require another adapter.

API keys are encrypted using Android Keystore AES-GCM and stored in app-private preferences. They are not committed to the repository. Prompts are sent to the selected provider when remote mode is used; review the provider's privacy and retention terms.

## Privacy

- API keys are encrypted with an Android Keystore AES-GCM key and stored in app-private preferences.
- API keys are not included in repository source or intentionally written to logs.
- API requests send the user's prompt to the configured provider; review that provider's privacy and retention terms.
- Use HTTPS endpoints only.
- No analytics integration is included by default.
- Android speech recognition may be handled by the device's selected recognition service. Review its settings and use an offline language pack/provider for fully offline recognition.
- Review Android permissions before enabling microphone or other device actions.

## Build

Open this project in Android Studio, allow Gradle sync, then run the `app` configuration on an Android device or emulator. The project targets a modern Android SDK; Android Studio may prompt you to install the required SDK components.

## Safety

Jarvis should ask for confirmation before sensitive actions such as sending messages, making calls, deleting files, changing security settings, or sharing location. Device-control features will be added incrementally and documented with their required permissions.

## Planned features

The [Self-improvement and Side-Hustle Assistant](docs/SELF_IMPROVEMENT_AND_SIDE_HUSTLE.md) specification describes a user-approved improvement workflow and a side-hustle planner. It is a design document, not implemented functionality.
