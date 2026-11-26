# Jarvis Android

A privacy-first Android voice assistant starter. The initial version is designed to run on-device and does not include cloud API keys or transmit conversation data.

## Current status

This repository is being built in stages. The starter app provides a local assistant interface, Android speech input where supported, and Android text-to-speech. Speech recognition and voice availability depend on the speech services and language packs installed on your device; some Android providers may use network services.

## Master roadmap

The [Master Product Scope and Implementation Roadmap](docs/MASTER_PRODUCT_SCOPE_AND_IMPLEMENTATION_ROADMAP.md) consolidates requested capabilities: voice/phone assistant, coding agents for Android/web/backend, specialist skills and agent creation, a persistent Dots-like task agent, client prospecting and side-hustle support, media tools, optional cloud storage, and safe self-improvement. It distinguishes planned features from implemented and tested features.

## Beginner setup

New to Android development? Follow the [Beginner Setup & Troubleshooting Guide](docs/BEGINNER_SETUP_AND_TROUBLESHOOTING.md) for Windows setup, connecting your phone, running the starter app, checking GitHub Actions, and resolving common errors by stage.

## Privacy

- No API keys or personal data should be committed.
- No cloud LLM or analytics integration is included by default.
- Android speech recognition may be handled by the device's selected recognition service. Review its settings and use an offline language pack/provider for fully offline recognition.
- Review Android permissions before enabling microphone or other device actions.

## Build

Open this project in Android Studio, allow Gradle sync, then run the `app` configuration on an Android device or emulator. The project targets a modern Android SDK; Android Studio may prompt you to install the required SDK components.

## Safety

Jarvis should ask for confirmation before sensitive actions such as sending messages, making calls, deleting files, changing security settings, or sharing location. Device-control features will be added incrementally and documented with their required permissions.

## Planned features

The [Self-improvement and Side-Hustle Assistant](docs/SELF_IMPROVEMENT_AND_SIDE_HUSTLE.md) specification describes a user-approved improvement workflow and a side-hustle planner. It is a design document, not implemented functionality.
