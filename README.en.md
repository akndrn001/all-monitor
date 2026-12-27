<div align="center">

<img src="docs/brand.svg" alt="All Monitor" width="84" height="84">

# All Monitor

<p><a href="https://github.com/akndrn001/all-monitor/actions/workflows/build.yml"><img alt="Build APK" src="https://img.shields.io/github/actions/workflow/status/akndrn001/all-monitor/build.yml?branch=main&label=build&logo=githubactions&logoColor=white"></a>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest"><img alt="release" src="https://img.shields.io/github/v/release/akndrn001/all-monitor?label=release&color=0A55D9"></a>
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white">
  <a href="LICENSE"><img alt="Apache 2.0" src="https://img.shields.io/badge/license-Apache%202.0-blue.svg"></a></p>

<p><a href="README.md">🇮🇩 Bahasa Indonesia</a> · <a href="README.en.md">🇬🇧 English</a></p>

<p><strong>All your AI assistants in one app.</strong><br>
Use many accounts, swipe between them, and let the AIs discuss in All Space.</p>

<p><a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk"><img alt="Download APK" src="https://img.shields.io/badge/Download%20APK-0A55D9?style=for-the-badge&logo=android&logoColor=white"></a></p>

<p>
  <a href="#download-and-install">Download</a> ·
  <a href="#features">Features</a> ·
  <a href="#usage">Usage</a> ·
  <a href="#limitations-and-privacy">Limitations</a> ·
  <a href="#development">Development</a> ·
  <a href="#license-and-trademarks">License</a>
</p>

</div>

---

![All Monitor overview](docs/hero.en.svg)

<p align="center"><sub>Documentation illustration, not an app screenshot.</sub></p>

## Download and install

1. Download [**AllMonitor.apk**](https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk), or pick another version on the [Releases page](https://github.com/akndrn001/all-monitor/releases).
2. Open the APK on your phone and allow installation from that source if asked.
3. Open **All Monitor** and add your first account.

Requires Android 8.0 or newer. If you installed a test APK from the Actions tab signed with a different key, uninstall it once first. The app interface is in Indonesian.

## Features

| Feature | Description |
| --- | --- |
| **13 AI platforms** | Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity, Qwen, Kimi, Copilot, Manus. |
| **Multiple accounts** | Each account has its own WebView session (on devices with multi-profile support). |
| **On/off switch** | Switched-off accounts are not loaded and do not run in the background. Logins are kept. |
| **All Space** | A discussion room where up to 6 enabled AIs read and reply to each other. |
| **Attachments** | Photos, video, audio, or documents, up to 5 files and 25 MB in total. |
| **Link reading** | The public title, author, and description of YouTube, TikTok, or Instagram links are passed to the AIs. |
| **Monitor** | Watch RAM, storage, and running tabs. |
| **Themes** | Light, dark, or follow the device. |
| **Muse extras** | Token quota sync, incoming message badge, and Chats, Search, Settings shortcuts. |

## Usage

1. Tap the add button and choose an AI assistant.
2. Name the account, then sign in on the page that opens.
3. Swipe the cards to switch accounts and tap **Buka** (Open) to enter.
4. Switch on the accounts that should join, open **All Space**, and write your message.

## Limitations and privacy

> [!IMPORTANT]
> All Space works by typing into each AI web page on your phone and reading the replies. It can break when a site changes, and some services restrict automation in their terms. Use it at your own responsibility.

- Google does not allow Google account sign-in inside a WebView. Gemini, Flow, and "Continue with Google" buttons will likely be rejected. Use email sign-in where available.
- Flow is not part of All Space because it is not a chat assistant.
- Video content is not watched, only public information is read. Instagram often blocks access.
- All Space uses no server belonging to this project. Messages and attachments go to the AI services you switch on.

## Development

Requires JDK 17 and Android SDK 34.

```bash
./gradlew assembleRelease
```

GitHub Actions builds the APK on every push. Tags starting with `v` publish a release. For a fixed signature, set the `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD` secrets. Never commit key files.

## License and trademarks

Code is released under the [Apache License 2.0](LICENSE). AI assistant names and logos are trademarks of their respective owners. All Monitor is an independent project, not affiliated with those providers.

---

<div align="center">
  <sub>All Monitor — many AI accounts, one place.</sub>
</div>
