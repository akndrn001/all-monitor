<div align="center">

<img src="docs/brand.svg" alt="All Monitor" width="88" height="88">

# All Monitor

**Manage multiple AI accounts in one place on Android and Windows.**

<p>
  <a href="https://github.com/akndrn001/all-monitor/actions/workflows/android.yml"><img alt="Android build" src="https://img.shields.io/github/actions/workflow/status/akndrn001/all-monitor/android.yml?branch=main&label=Android%20build&logo=githubactions&logoColor=white"></a>
  <a href="https://github.com/akndrn001/all-monitor/actions/workflows/pc.yml"><img alt="Windows build" src="https://img.shields.io/github/actions/workflow/status/akndrn001/all-monitor/pc.yml?branch=main&label=Windows%20build&logo=githubactions&logoColor=white"></a>
  <img alt="Latest release" src="https://img.shields.io/github/v/release/akndrn001/all-monitor?label=release&color=0A55D9">
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Windows 10/11" src="https://img.shields.io/badge/Windows-10%2F11-0078D4?logo=windows&logoColor=white">
  <a href="LICENSE"><img alt="Apache 2.0" src="https://img.shields.io/badge/license-Apache%202.0-blue.svg"></a>
</p>

<p><a href="README.md">🇮🇩 Bahasa Indonesia</a> · <a href="README.en.md">🇬🇧 English</a></p>

<p>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk"><img alt="Download Android APK" src="https://img.shields.io/badge/DOWNLOAD-ANDROID%20APK-0A55D9?style=for-the-badge&logo=android&logoColor=white&labelColor=111827"></a>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor-Setup.exe"><img alt="Download Windows installer" src="https://img.shields.io/badge/DOWNLOAD-WINDOWS%20INSTALLER-0078D4?style=for-the-badge&logo=windows&logoColor=white&labelColor=111827"></a>
</p>
<p>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor-PC.zip">Windows portable (.zip)</a> ·
  <a href="https://github.com/akndrn001/all-monitor/releases">All releases</a>
</p>

</div>

---

![All Monitor overview](docs/hero.en.svg)

<p align="center"><sub>Documentation illustration, not a live application screenshot.</sub></p>

## About

All Monitor is a multi-platform application for opening and managing multiple AI service accounts in one interface. It is available in two editions:

| Edition | Technology | Minimum system | Package |
| --- | --- | --- | --- |
| **Android** | Kotlin, Jetpack Compose, Android WebView | Android 8.0 (API 26) | APK |
| **Windows PC** | C#, WPF, WebView2 | 64-bit Windows 10/11 | EXE installer or portable ZIP |

The two editions operate independently. Account data and browser sessions are stored locally on each device; sessions are not automatically synchronized between Android and PC. This project does not operate a backend that relays user messages.

## Download and install

### Android

1. Download [AllMonitor.apk](https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk).
2. Install it on Android 8.0 or later.
3. Open the app, add an AI platform, and sign in.

### Windows PC

**Installer (recommended)**

1. Download [AllMonitor-Setup.exe](https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor-Setup.exe).
2. Run the installer and choose a drive and data folder.
3. Complete setup, launch All Monitor, and add accounts.

**Portable (no installation)**

1. Download [AllMonitor-PC.zip](https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor-PC.zip).
2. Extract the ZIP to a folder.
3. Run `AllMonitor.exe` from the extracted folder.

Windows requires the WebView2 Runtime. It is commonly available on modern Windows systems; otherwise install the [Microsoft Edge WebView2 Runtime](https://developer.microsoft.com/microsoft-edge/webview2/). The PC app is not digitally code-signed, so Windows SmartScreen may display a warning. Every PC package is scanned by Microsoft Defender in the build workflow.

To update the PC edition, close the app and run the latest installer. Your selected data folder is preserved. During uninstall, you can choose whether account data should be deleted or kept.

## Features

### Account management

- Supports 13 platforms: **Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity, Qwen, Kimi, Copilot, and Manus**.
- Each account has its own profile and browser session.
- Add, rename, reorder, enable/disable, reset sessions, or delete profiles.
- Disabled accounts do not need to be deleted; their login data remains until the session is reset or the profile is removed.

### Windows-specific features

- Open multiple accounts at the same time in split view.
- Reorder accounts with drag-and-drop.
- Keyboard shortcuts: `Ctrl+1…9` to select an account and `Ctrl+K` to search.
- Per-account zoom controls.
- Light, dark, or Windows-following theme.
- Choose a data folder location, including a drive other than C:.
- Cache manager, downloads, session reset, and uninstall options.

### Monitoring and Muse

- **Android:** monitor device RAM, app heap, estimated WebView profile storage, active tabs, and connection-check latency.
- **Windows:** monitor running pages, application memory usage, data-folder size, and account status.
- **Muse:** read Weekly and Additional/Permanent quota information when the page data format is available, and store the synchronization time.

Monitoring values on Android and Windows come from different measurement sources. Connection latency is a connectivity check, not a measurement specific to an AI provider's server.

## Compatibility notes

- Google sign-in through WebView may be rejected by Google's policies. Use another sign-in method offered by the service.
- Android cookie/session isolation depends on Android System WebView supporting Multi-Profile.
- The Windows edition requires the WebView2 Runtime.
- AI service websites may change their pages or login flows, which can require app updates.
- Muse quota parsing may fail if its page, endpoint, or data structure changes.
- Usage limits, features, and service availability are controlled by each AI provider.

## Privacy and security

- Profiles, preferences, cookies, cache, and browser sessions are managed in the app's local storage.
- No All Monitor backend server relays user conversations to AI providers.
- Android and PC data remain separate; the app does not synchronize them.
- Resetting a session or deleting a profile can remove associated login data. Review confirmation prompts before proceeding.
- Do not enter passwords, tokens, or confidential information into untrusted AI services.

## Development

### Repository structure

```text
.
├── .github/
│   ├── pc-test/                 # Automated Windows app tests
│   └── workflows/
│       ├── android.yml          # APK build and release
│       └── pc.yml               # Windows build and release
├── android/                     # Android application
├── pc/
│   ├── AllMonitor/              # Windows application
│   │   ├── ui/                  # HTML/CSS/JavaScript interface
│   │   ├── MainWindow.cs
│   │   └── Data.cs
│   └── Setup/                   # Windows installer
├── docs/
├── LICENSE
├── README.md
└── README.en.md
```

### Build Android

Requirements: JDK 17 and Android SDK versions specified by the project configuration.

```bash
git clone https://github.com/akndrn001/all-monitor.git
cd all-monitor/android
./gradlew assembleDebug
./gradlew assembleRelease
```

### Build Windows

Requirements: Windows, .NET 8 SDK, and project dependencies.

```powershell
git clone https://github.com/akndrn001/all-monitor.git
cd all-monitor
dotnet build pc/AllMonitor/AllMonitor.csproj -c Release -o out/AllMonitor
```

The Windows workflow also builds the installer, creates a portable ZIP, runs application/installer smoke tests, scans the packages with Microsoft Defender, and generates SHA-256 checksums.

### Build and publish with version tags

Both workflows support release publishing for version tags prefixed with `v` (for example, `v0.2`).

- The Android workflow builds the APK. Publishing the Android release APK requires GitHub Actions Secrets `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD`.
- The Windows workflow builds `AllMonitor-Setup.exe`, `AllMonitor-PC.zip`, and `SHA256SUMS-PC.txt`, then uploads them to the GitHub Release with the same tag.
- If `docs/release/vX.Y.md` is not available, the Windows workflow uses GitHub-generated release notes.
- Builds from the `main` branch create Actions artifacts for testing; they do not replace files in a stable release.

The current release tag when this documentation was updated is `v0.1`. It already includes the Android APK, Windows installer, portable ZIP, and Windows checksums.

To verify the installer checksum after downloading:

```powershell
certutil -hashfile AllMonitor-Setup.exe SHA256
```

Compare the output with the `AllMonitor-Setup.exe` entry in [SHA256SUMS-PC.txt](https://github.com/akndrn001/all-monitor/releases/latest/download/SHA256SUMS-PC.txt).

## License and trademarks

All Monitor source code is released under the [Apache License 2.0](LICENSE). AI platform names and logos are trademarks of their respective owners. All Monitor is an independent project and is not affiliated with those service providers.

---

<div align="center">
  <sub>All Monitor — multiple AI accounts, one place.</sub>
</div>
