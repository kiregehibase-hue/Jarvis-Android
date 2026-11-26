# Jarvis Android — Beginner Setup & Troubleshooting

This guide is for beginners using Windows 10/11 and an Android phone such as the Lava Bold N2.

> **Project status:** Jarvis is an early starter project. The voice screen currently uses Android speech recognition and text-to-speech. Features in the roadmap—offline LLMs, media generation/editing, MCP, cloud archive, personal digest, and advanced automation—are not all implemented. Do not assume a feature is ready until its code, tests, and device checks are complete.

## 1. What you need

- A Windows 10/11 PC with internet access.
- Android Studio (stable release) and its Android SDK tools.
- Git, if you want to clone and update the project.
- Your Android phone and a USB data cable.
- At least several GB of free PC disk space for Android Studio and SDK downloads.

## 2. Download the project

### Option A — Git

1. Install Git for Windows from https://git-scm.com/download/win.
2. Open **Command Prompt**.
3. Run:

   ```bat
   cd %USERPROFILE%\Downloads
   git clone https://github.com/kiregehibase-hue/Jarvis-Android.git
   cd Jarvis-Android
   ```

   If the repository is private, sign in with an authorized GitHub account when Git requests access. Never paste a password, personal access token, or signing key into chat or commit it to the repository.

### Option B — ZIP

1. Open the repository page in your browser.
2. Choose **Code → Download ZIP**.
3. Extract the ZIP to a simple path, for example `C:\Users\<your-user>\Downloads\Jarvis-Android`.
4. Do not work inside the ZIP preview.

## 3. Open and sync in Android Studio

1. Install Android Studio from https://developer.android.com/studio.
2. Start Android Studio and choose **Open**.
3. Select the folder containing `settings.gradle.kts` and `build.gradle.kts`.
4. Allow Gradle sync to finish. Install any Android SDK components Android Studio explicitly requests.
5. Wait for indexing to finish before running.

The project currently uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile SDK 35, and minimum Android API 26. The repository does not currently include a Gradle wrapper, so using Android Studio's configured Gradle is the simplest beginner path.

## 4. Run on your Android phone

1. On the phone, open **Settings → About phone** and tap **Build number** seven times (menu names can vary).
2. Return to Settings → **Developer options** and enable **USB debugging**.
3. Connect the phone with a data-capable USB cable; accept the debugging prompt on the phone.
4. In Android Studio, select the phone in the device dropdown.
5. Press **Run ▶** for the `app` configuration.
6. Grant microphone permission only if you want to try voice input.

If your phone does not appear, try another cable/USB port, unlock the phone, choose file-transfer mode if offered, and install the device's USB driver if Windows requires one.

## 5. Try the current starter features

- Tap the microphone button and speak a short phrase.
- Android's selected speech-recognition service handles recognition. It may use the internet; offline recognition is not guaranteed.
- Android Text-to-Speech speaks the starter response if a voice engine/language is installed.
- The current response logic is basic demonstration logic, not a full AI model or unrestricted phone control.

## 6. Run repository checks

The GitHub Actions workflow at `.github/workflows/android-validation.yml` is intended to build the debug APK and run unit tests on pushes, pull requests, or manual runs.

1. Open the repository on GitHub.
2. Select **Actions**.
3. Open the latest **Android validation** run.
4. Expand the failed step and copy its error text for troubleshooting.

A workflow file being present does not prove that the build passes. Check the run result.

## 7. Troubleshooting by stage

### Download / Git

**Error: repository not found or permission denied**
- Confirm you are signed into the GitHub account that has access to this private repository.
- Check the repository URL and ask the owner to grant access if needed.
- Do not make the repository public just to fix authentication.

**Error: `git is not recognized`**
- Install Git for Windows, close and reopen Command Prompt, then run `git --version`.

**ZIP extraction produces nested folders**
- Open the extracted folders until you find `settings.gradle.kts`; open that folder in Android Studio.

### Android Studio / Gradle sync

**Gradle sync fails or says SDK is missing**
- Open **Tools → SDK Manager** and install Android SDK Platform 35 and the SDK Build-Tools version requested by the error.
- Check internet access, proxy settings, and available disk space.
- Use the Gradle and Android Gradle Plugin versions declared in the repository; do not randomly upgrade them to resolve a different error.

**JDK / Java version error**
- In Android Studio, open **Settings → Build, Execution, Deployment → Build Tools → Gradle** and use the JDK bundled with Android Studio (Embedded JDK), unless the error specifies another supported version.

**Could not resolve dependency / timeout**
- Retry after checking internet access and repository availability.
- If using a proxy/VPN, verify Android Studio's proxy settings.
- Do not download unknown replacement JARs from unofficial sites.

**No Gradle wrapper / wrapper missing**
- This repository currently has no `gradlew` wrapper. Use Android Studio's Gradle integration or an installed compatible Gradle. Do not run a guessed wrapper command.

### Build / install

**`SDK location not found`**
- In Android Studio, set the Android SDK path under **SDK Manager** or create `local.properties` with the correct local `sdk.dir`. Keep `local.properties` out of Git.

**`INSTALL_FAILED_VERSION_DOWNGRADE`**
- Uninstall the existing development build from the phone, then run again. Uninstalling removes that app's local data.

**`INSTALL_FAILED_INSUFFICIENT_STORAGE`**
- Free phone storage and retry.

**App installs but closes immediately**
- In Android Studio, open **View → Tool Windows → Logcat**, select the device and Jarvis process, reproduce the crash, and copy the exception plus stack trace. Avoid sharing private content from logs.

### Phone / speech

**Phone not listed**
- Unlock phone, enable USB debugging, accept the RSA prompt, use a data cable, and try another USB port. On Windows, install the manufacturer's USB driver if needed.

**Microphone button does not work**
- Check Android app permissions for Jarvis and allow microphone access.
- Confirm a speech-recognition service is installed and enabled.
- Check internet or download an offline language pack if your selected recognizer supports it. The app does not currently guarantee offline speech recognition.

**No spoken response**
- Check media volume and Android Text-to-Speech settings; install/select a voice and language.
- Reopen the app and try again.

**Voice input says unavailable**
- The device's selected speech service may not support recognition. Try enabling/updating a supported recognition service in Android settings.

### GitHub Actions

**Workflow fails before Gradle starts**
- Inspect checkout, Java setup, Android SDK setup, and Gradle setup logs; fix the first failing step, not later symptoms.

**SDK platform or build-tools missing**
- Check the workflow log for the exact requested package and ensure the workflow installs it.

**Gradle build fails**
- Open the first Gradle error in the log. Distinguish dependency-resolution errors from Kotlin compilation errors.
- Reproduce locally in Android Studio, fix the source/configuration, commit, and rerun Actions.

**Unit-test task fails**
- Read the failing test name and assertion. Fix the test or implementation based on intended behavior; do not remove tests just to make CI green.

## 8. Privacy and safety

- Do not commit API keys, OAuth tokens, passwords, model files, personal records, or Android signing keys.
- Do not enable cloud upload until its provider, permissions, encryption, and deletion behavior are reviewed.
- Offline mode should not use network services. Android speech recognition may use a provider that sends audio to a service; verify provider settings.
- Require confirmation before sending/sharing media, deleting files, changing security settings, or taking actions that affect other people.
- Keep backups of important work before uninstalling the app or clearing its data.

## 9. What to include when asking for help

Share:
1. The stage (download, sync, build, install, voice, or Actions).
2. The exact error message and the first relevant stack trace lines.
3. Android Studio version, Windows version, and phone Android version.
4. What you tried immediately before the error.

Remove tokens, passwords, personal files, phone numbers, and other private data from logs before sharing.

## 10. Feature readiness checklist

Do not mark a feature complete until it has:
- implementation in the app;
- clear permissions and privacy behavior;
- unit or integration tests where practical;
- a successful debug build;
- a manual test on the target phone, or an explicit note that device testing is pending;
- documented known limitations and recovery steps.
