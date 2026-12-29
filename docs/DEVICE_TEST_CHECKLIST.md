# Jarvis Android — Physical Device Acceptance Checklist

This checklist is required before calling the Android app deployment-ready. CI success is not a substitute for device testing.

## Install and launch
- [ ] Install the debug APK produced by the latest successful Android validation run.
- [ ] Confirm the app installs and launches on a supported Android version (API 26 or newer).
- [ ] Confirm the app relaunches cleanly after force-stop and device restart.
- [ ] Confirm microphone permission is requested only when needed and denial is handled without a crash.

## Speech and local commands
- [ ] Test speech recognition with the device's selected speech service.
- [ ] Test the app with the device offline and record whether the installed speech service supports offline recognition.
- [ ] Confirm spoken responses work and unsupported TTS languages show a useful message.
- [ ] Test web search, Wi-Fi settings, Bluetooth settings, phone settings, camera, calendar, contacts, navigation, alarm, and timer commands.
- [ ] Test call-by-number and text-by-number commands and confirm they only open the system dialer/message composer; they must not place calls or send messages automatically.
- [ ] Test missing handlers and unavailable apps; Jarvis should explain the failure rather than crash.

## API settings and privacy
- [ ] Save a test provider configuration and confirm it survives app restart.
- [ ] Confirm the API key field clears after saving and the key is not displayed in the UI.
- [ ] Test successful and failed provider connections using a provider account you control.
- [ ] Confirm removing the key disables remote AI and local commands still work.
- [ ] Review provider privacy, retention, and possible usage charges before using real prompts.
- [ ] Confirm no API key appears in logs, screenshots, exported files, or task descriptions.

## Agents and tasks
- [ ] Create an agent and task, close the screen, reopen it, and confirm both persist.
- [ ] Force-stop/restart the app and confirm saved tasks remain available.
- [ ] Run a queued task only after explicitly tapping the run button.
- [ ] Confirm a completed task stores its text result.
- [ ] Simulate a provider/network failure and confirm the task is marked failed.
- [ ] Close the task screen while a task is running and confirm it returns to the queue.
- [ ] Confirm the text-only runner does not claim to edit files, execute commands, browse, or publish.

## Deployment blockers
- [ ] No crashes or data loss in the above tests.
- [ ] Confirm permissions, battery behavior, supported Android versions, and provider requirements are documented.
- [ ] Record device model, Android version, test date, and any failures before release.
