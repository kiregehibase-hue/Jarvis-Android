# Owner adaptation and self-developing skills

## Owner-aware assistant

Jarvis may adapt to its owner's explicitly provided preferences, such as preferred name, language, response style, routines, and approved app/action preferences. Store this profile locally, make it inspectable and editable, and provide clear controls to forget individual items or clear all local memory. Do not infer sensitive traits or treat guesses as facts. Ask before saving a new preference when it is not clearly intended to be remembered.

## Skill system

A skill is a small, named capability with:
- a description and supported intents;
- declared Android permissions and data access;
- implementation and tests;
- a version and change history;
- an explicit approval state.

Skills should run with least privilege, use documented Android APIs, and be disabled by default until reviewed. Skills must not secretly collect data, bypass Android permission prompts, disable security controls, or perform external actions without confirmation.

## Self-development loop

1. Identify a repeated request or a gap from user feedback.
2. Propose a skill and explain its purpose, permissions, and data handling.
3. Generate a draft in an isolated workspace; do not execute generated code automatically.
4. Run static checks and tests in a restricted environment.
5. Show the owner a readable change summary and request approval.
6. Install/enable only after approval; keep a versioned rollback path.
7. Record feedback locally and use it to propose improvements—not silently rewrite or deploy itself.

## Owner understanding

Use explicit corrections and feedback to improve preferences. Keep facts, temporary context, and uncertain inferences separate. Never claim to understand the owner completely. The owner can review, edit, export, or erase the local profile.

## Current status

This document defines the intended behavior; it is not yet an implemented or tested runtime feature. Android app code, local storage, skill execution isolation, and approval UI must be implemented and tested before describing this capability as available.
