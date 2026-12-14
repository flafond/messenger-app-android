# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Mesibo Messenger for Android: a single-module (`:app`) Java app providing chat, calls and conferencing on top of the closed-source mesibo SDKs. The Kotlin, iOS, web and Flutter versions and the backend live in separate repos (linked in `README.md`). Setup and customization tutorial: https://docs.mesibo.com/tutorials/open-source-whatsapp-clone/

## Commands

Run from the repo root in PowerShell. `JAVA_HOME` is not set in the shell, so set it to JDK 21, the same JDK Android Studio uses for this project (`java.home` in `.gradle/config.properties`):

```powershell
$env:JAVA_HOME = "C:\Users\frank\.jdks\jbr-21.0.11"
.\gradlew.bat assembleDebug    # build the debug APK
.\gradlew.bat installDebug     # build and install on a connected device/emulator
.\gradlew.bat lintDebug        # Android lint; HTML report in app/build/reports/
```

- **Do not use Android Studio's bundled JDK** (`C:\Program Files\Android\Android Studio\jbr`, JDK 25). Gradle 8.7 / AGP 8.5.0 predate it: compiling works, but `lintAnalyze*` tasks crash with only the version string (`> 25.0.4.1`) as the error.
- **Lint currently fails on one real error** (`NewApi` in `BackupRestore.java`); it is tracked in `issues.md` and deliberately not fixed yet. Expect `lintDebug` and `build` to fail until it is.
- **There are no tests**: no `src/test` or `src/androidTest`, and no test dependencies in `app/build.gradle`.
- **No Jetpack Compose**: the app's own screens are XML layouts (`res/layout`), and the rest are mesibo SDK screens.

## Build configuration

- `app/build.gradle` applies a **remote script**, `https://cdn.mesibo.com/android/mesibo.gradle`. It supplies `compileSdk`/`minSdk`/`targetSdk`, `versionCode`/`versionName` and every `com.mesibo.api:*` version (`getMesiboProperty`, `getMesiboVersion`), so these values are not in the repo and can change without a commit.
- `/code/android/java/buildscripts/mesibo.gradle` in the root `build.gradle` is for Mesibo's own team and is skipped when absent.
- Source/target is Java 8 (lambdas are fine; no `var`, records, etc.).
- `com.google.gms.google-services` must stay applied at the bottom of `app/build.gradle`. The FCM sender id comes from `app/google-services.json`.
- `GOOGLE_MAP_KEY` in `AndroidManifest.xml` is a placeholder; the maps location picker needs a real key.

## Architecture

Most screens are **not in this repo**. The chat list, messages, profiles, calls, login and welcome screens come from the SDK artifacts; this app configures them, launches them and answers their callbacks. To change a screen, look for a listener hook or options object first. The only activities here are `StartUpActivity` and `AppSettings/SettingsActivity`.

| SDK package | Role | Where the app plugs in |
|---|---|---|
| `com.mesibo.api` | Messaging core, profiles, database, contacts | `MesiboListeners` |
| `com.mesibo.messaging` (`MesiboUI`) | Chat UI, dialogs (`MesiboDialogs`) | `UIListener` |
| `com.mesibo.calls.api` (`MesiboCall`) | Calls and conferencing | `CallListeners` |
| `com.mesibo.uihelper` | Welcome/login screens, permissions | `UIManager` launches; `MesiboListeners` handles login |

All navigation into SDK or app screens goes through `UIManager`.

### Startup and session

1. `MainApplication.onCreate` applies the theme, loads `AppConfig`, then calls `SampleAPI.init`. If a token is saved, this starts mesibo, so the app is live whenever the process is, even with no activity. `AutoStart` (boot/restart broadcast) is deliberately empty for this reason.
2. `SampleAPI.startMesibo` registers the listeners and starts the SDK. **Order matters**: access token, then `setDatabase` (which ties the database to the user), then anything using `Mesibo.setKey`/`readKey`, then `Mesibo.start`.
3. `StartUpActivity` is a trampoline: no token goes to welcome/login, otherwise permissions and then the chat list. Every path must end in `finish()`, or users see a blank screen when the task is resumed (see its class comment).

Login: the SDK login screen calls `MesiboListeners.MesiboLoginUiHelper_onLogin`, which calls `SampleAPI.login`. `SampleAPI.parseResponse` saves the token and starts mesibo, and only then does `MesiboListeners.mHandler` navigate (edit profile for new users, otherwise `StartUpActivity`).

Logout: `SampleAPI.startLogout` asks the backend, and the response triggers `forceLogout`. The SDK's signed-out/auth-fail statuses and an `AUTHFAIL` API response also call `forceLogout` directly.

### Backend API

`SampleAPI` is also the backend client: JSON POSTs with an `op` field (`login`, `logout`) to `mApiUrl` (`https://messenger.mesibo.com`). Change that URL to use a self-hosted [messenger-app-backend](https://github.com/mesibo/messenger-app-backend). Responses are Gson-mapped to `SampleAPI.Response` and may also carry upload/download URLs and invite text, which are saved in `AppConfig`.

### Where state is stored

- `AppConfig`: Gson JSON in SharedPreferences; token, phone, URLs, invite. Call `AppConfig.save()` after changing a field. `uniqueid` must survive logout.
- `Mesibo.setKey`/`readKey`: per-user settings in the mesibo database. Booleans are stored as empty = enabled, `"0"` = disabled.
- `app_settings` SharedPreferences: the theme, kept outside mesibo because it is applied before mesibo starts.

### Notifications and push

- An FCM push only wakes the process so mesibo can connect and fetch messages; its payload is ignored (`fcm/MesiboPushHelper`).
- Message notifications go `MesiboListeners.Mesibo_onMessage` → `SampleAPI.notify` → `NotifyUser`. Suppression rules (chat open, muted, settings, calls) are split between the first two. Missed calls come from `CallListeners` instead.
- Android notification channel settings are immutable once created, so changing them in `NotifyUser` requires a new channel id.

### Inactive code

`MesiboFileTransferHelper` is instantiated in `startMesibo`, but its `Mesibo.addListener` registration is commented out, so editing it has no effect on transfers as things stand. `getMediaAutoDownload` is only consulted there.
