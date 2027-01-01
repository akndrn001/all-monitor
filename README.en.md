<div align="center">

<img src="docs/brand.svg" alt="All Monitor" width="84" height="84">

# All Monitor

<p>
  <a href="https://github.com/akndrn001/all-monitor/actions/workflows/android.yml"><img alt="Build APK" src="https://img.shields.io/github/actions/workflow/status/akndrn001/all-monitor/android.yml?branch=main&label=build&logo=githubactions&logoColor=white"></a>
  <img alt="Version 0.1" src="https://img.shields.io/badge/version-0.1-0A55D9?style=flat">
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8%2B-3DDC84?style=flat&logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat&logo=jetpackcompose&logoColor=white">
  <img alt="AndroidX WebKit" src="https://img.shields.io/badge/AndroidX-WebKit-3DDC84?style=flat&logo=android&logoColor=white">
  <a href="LICENSE"><img alt="Apache License 2.0" src="https://img.shields.io/badge/license-Apache%202.0-blue.svg"></a>
</p>

<p><a href="README.md">🇮🇩 Bahasa Indonesia</a> · <a href="README.en.md">🇬🇧 English</a></p>

<p>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk"><img alt="Download latest APK" src="https://img.shields.io/badge/DOWNLOAD%20APK-LATEST%20RELEASE-0A55D9?style=for-the-badge&logo=android&logoColor=white&labelColor=111827"></a>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor-Setup.exe"><img alt="Download PC version" src="https://img.shields.io/badge/DOWNLOAD%20PC-WINDOWS-0A55D9?style=for-the-badge&logo=windows&logoColor=white&labelColor=111827"></a>
</p>

<p><strong>All your AI accounts in one Android app.</strong><br>
Manage multiple accounts, swipe between them, and monitor device usage.</p>

<p>
  <a href="#quick-start">Quick start</a> ·
  <a href="#features">Features</a> ·
  <a href="#architecture-overview">Architecture</a> ·
  <a href="#usage">Usage</a> ·
  <a href="#limitations-and-compatibility">Limitations</a> ·
  <a href="#privacy-and-security">Privacy &amp; security</a> ·
  <a href="#development">Development</a> ·
  <a href="#license-and-trademarks">License</a>
</p>

</div>

---

![All Monitor overview](docs/hero.en.svg)

<p align="center"><sub>Original documentation illustration, not a live screenshot of the application.</sub></p>

> [!IMPORTANT]
> **Login and session compatibility.** Google restricts Google Account sign-in through WebView, so “Continue with Google” may be rejected in Gemini, Flow, or other services. Per-account session isolation also depends on Android System WebView supporting the Multi-Profile feature on the device.

## Overview

All Monitor is an Android application built with Kotlin and Jetpack Compose for managing multiple AI service accounts in one place. Each account opens through an in-app WebView; this project does not operate a backend server.

| Area | Purpose |
| --- | --- |
| **Home** | Add AI accounts, name profiles, change avatars, swipe between them, and enable or disable accounts. |
| **Monitor** | Inspect device RAM, app heap, WebView profile storage, active tabs, and connection-check latency. |
| **Muse** | Read Weekly and Additional quota information from Muse when the account is signed in and the data can be recognized. |
| **Settings** | Change the theme, card sound effects, background message monitoring, and manage active WebView tabs. |

## Quick start

1. Open this repository's [Releases page](https://github.com/akndrn001/all-monitor/releases).
2. Download the APK from the **Assets** section of an available release.
3. Install it on Android 8.0 (API 26) or later.
4. Open All Monitor, choose an AI platform, name the profile, and sign in through the available page.

When no release is available, use the [Actions tab](https://github.com/akndrn001/all-monitor/actions) to inspect APK build artifacts. Actions artifacts are temporary and are different from APK files published on GitHub Releases.

## PC version (Windows)

1. Download and run [AllMonitor-Setup.exe](https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor-Setup.exe).
2. Choose a drive (D:, E:, and so on) and a data folder, then click **Pasang** (Install).
3. Open All Monitor and add accounts.

No install: download [AllMonitor-PC.zip](https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor-PC.zip) and extract it.

If Windows shows a SmartScreen warning, choose **More info → Run anyway** (the app is not code signed). Requires 64-bit Windows 10/11 with Microsoft Edge WebView2 Runtime, which is usually preinstalled.

Features: multiple accounts with separate logins, split view, drag to reorder, `Ctrl+1…9` and `Ctrl+K`, a new chat on every account switch (except Muse), dark mode, Muse quota and cache cleaning.

The window fits your screen, and the sidebar collapses on narrow windows.

To update, close the app and run the new installer. Your data folder is kept.

**Uninstall:** Windows Settings → Apps → All Monitor → Uninstall. Keep **Hapus semua data akun** (delete all account data) checked to leave nothing behind, or uncheck it to keep your logins.

**File safety:** every build is scanned with Microsoft Defender in GitHub Actions. Verify your download against [SHA256SUMS-PC.txt](https://github.com/akndrn001/all-monitor/releases/latest/download/SHA256SUMS-PC.txt) using `certutil -hashfile AllMonitor-Setup.exe SHA256`.

## Features

### Account management

- Supports **13 AI platforms**: Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity, Qwen, Kimi, Copilot, and Manus.
- Each profile has a name, platform, avatar, usage history, and enabled/disabled state.
- Swipe account cards to switch profiles or open a card to continue its WebView session.
- The **on/off** switch stops an account's WebView without deleting its profile. Login data remains stored unless the session is reset or the profile is deleted.
- Account profiles and metadata are stored locally in the app's private storage.

### Device monitoring

- **Device RAM:** overall device memory usage.
- **App heap:** the All Monitor process heap, not a separate measurement of WebView RAM.
- **Profile storage:** an estimated size of WebView data, cache, and application files calculated by the app.
- **Active tabs:** the number of running WebViews; Monitor displays the count against a 6-tab capacity.
- **Connectivity:** checks <code>google.com/generate_204</code>; the reported latency is not a Muse-server-specific measurement.

### Muse integration

- Reads Weekly and Additional usage percentages when quota data is available.
- Saves retrieved values and synchronization time to the account profile.
- Shows incoming-message badges and supported shortcuts to Chats, Search, and Settings.

### UI and convenience

- Light, dark, or system theme.
- Lightweight sound effects when swiping account cards.
- Background message monitoring for WebViews that remain active.
- GitHub update checks can be enabled by setting the build property <code>update.repo</code>.

## Architecture overview

<pre><code>All Monitor (Android)
├── Jetpack Compose
│   ├── Home
│   ├── Monitor
│   └── Settings
├── AccountRepository
│   └── Local profile metadata and preferences
├── MuseWebViewManager
│   └── WebView sessions and browser profiles
└── TelemetryCollector
    └── RAM, heap, storage, WebView, connectivity</code></pre>

- **UI:** Jetpack Compose and Material 3.
- **Web sessions:** Android WebView with AndroidX WebKit. Isolated profiles are used when the device supports <code>MULTI_PROFILE</code>.
- **Storage:** SharedPreferences and the app's private directories; web session data is managed by WebView.

## Usage

### 1. Add an account

1. Tap the add button on the Home page.
2. Choose one of the 13 AI platforms.
3. Enter a profile name and choose an avatar style.
4. Open the login page and sign in using a method supported by that website.

### 2. Manage multiple accounts

- Swipe cards to switch accounts.
- Open a card to enter its WebView session.
- Use the on/off switch to stop or enable account loading.
- Open account details to rename, change the avatar, reset the session, or delete the profile.

**Note:** resetting a session removes that profile's login data and requires signing in again. Deleting a profile also removes its related session data from the device.

### 3. Monitor the device

Open the **Monitor** tab to view RAM, app heap, WebView storage, active account count, and connection-check status. Use the refresh control to collect a new snapshot.

## Limitations and compatibility

| Condition | Impact |
| --- | --- |
| Android below 8.0 | Not supported by the current app configuration. |
| WebView does not support Multi-Profile | Cookie/session isolation between accounts cannot be guaranteed. |
| Google sign-in inside WebView | May be rejected by Google policy. Use another sign-in method offered by the service. |
| AI service restrictions | Some providers may restrict automation or account use through WebView. |
| Muse quota parsing | May fail if Muse changes its page, endpoint, or data format. |

## Privacy and security

- **No project backend:** messages are not routed through an All Monitor server.
- **On-device sessions:** cookies, browser profiles, cache, and account metadata are managed in the private storage of the Android app.
- **Android permissions:** the app uses internet access, notifications, and a FileProvider for update installation.
- **Build credentials:** never commit keystores, passwords, tokens, or secret files to the repository. Use GitHub Actions Secrets for release signing keys.

Do not submit confidential information to AI services unless you understand the provider's privacy and data-handling policies.

## Development

### Requirements

- JDK 17
- Android SDK with Android 34 platform
- Android Gradle Plugin and dependencies specified in the project configuration

### Build locally

<pre><code>git clone https://github.com/akndrn001/all-monitor.git
cd all-monitor/android

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease</code></pre>

APK output directories:

<pre><code>android/app/build/outputs/apk/debug/
android/app/build/outputs/apk/release/</code></pre>

On Windows, use <code>gradlew.bat</code> instead of <code>./gradlew</code>.

### GitHub Actions build and release

The [Build APK](.github/workflows/android.yml) workflow runs on pushes and can also be started manually from GitHub Actions.

- The build creates a release APK and uploads it as an Actions artifact.
- Tags prefixed with <code>v</code> run the GitHub Release publishing step.
- Publishing a release requires the GitHub Actions Secrets <code>KEYSTORE_BASE64</code> and <code>KEYSTORE_PASSWORD</code>, matching the workflow configuration.
- Without a fixed keystore, normal builds use debug signing; the release workflow stops publishing so a release APK is not signed with a temporary key.

To publish the current app version <code>0.1</code> from a local repository clone, create and push the <code>v0.1</code> tag after both GitHub Actions Secrets above are configured:

<pre><code>git tag -a v0.1 -m "All Monitor v0.1"
git push origin v0.1</code></pre>

The workflow then reads release notes from <code>docs/release/v0.1.md</code> and uploads <code>AllMonitor.apk</code> to GitHub Releases.

To enable update checks from inside the app, set the following Gradle property for this repository:

<pre><code>update.repo=akndrn001/all-monitor</code></pre>

Without this property, the in-app update checker has no repository target.

### Tech stack

| Technology | Role |
| --- | --- |
| Kotlin | Primary programming language |
| Jetpack Compose | Android UI |
| Material 3 | UI components |
| AndroidX WebKit | Modern WebView features and Multi-Profile support |
| Android WebView | Hosts AI service websites |
| Kotlin Coroutines | Asynchronous tasks and session management |
| GitHub Actions | APK builds and release publishing |

### Repository structure

<pre><code>.
├── .github/
│   └── workflows/
│       ├── android.yml
│       └── pc.yml
├── android/              # phone app
│   ├── app/src/main/
│   │   ├── java/com/allmonitor/app/
│   │   └── res/
│   └── gradle/
├── pc/                   # Windows app
│   └── AllMonitor/
│       ├── ui/
│       ├── MainWindow.cs
│       └── Data.cs
├── docs/
├── LICENSE
├── README.md
└── README.en.md</code></pre>

### Contributing

1. Fork the repository and create a branch for your changes.
2. Keep UI, account management, WebView, and monitoring modules separated.
3. Run <code>./gradlew assembleDebug</code> before opening a pull request.
4. Include reproduction steps for bug fixes and describe any impact on account sessions.

## License and trademarks

All Monitor source code is released under the [Apache License 2.0](LICENSE). AI platform names and logos are trademarks of their respective owners. All Monitor is an independent project and is not affiliated with those service providers.

---

<div align="center">
  <sub>All Monitor — multiple AI accounts, one place.</sub>
</div>
