# All Monitor

Aplikasi Android untuk memakai banyak akun dari banyak asisten AI dalam satu tempat.
Setiap akun punya sesi WebView sendiri.

**Platform:** Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity.

## Cara pakai
1. Tekan tombol tambah, pilih asisten AI.
2. Beri nama akun, lalu login di halaman yang terbuka.
3. Geser kartu untuk pindah akun, tekan **Buka** untuk masuk.

## Khusus akun Muse
Sync kuota token, badge pesan masuk, pintasan Chats/Search/Settings, dan ruang Grup.

## Batasan login
Google tidak mengizinkan login akun Google di dalam WebView. Gemini, Flow, dan tombol
"Lanjutkan dengan Google" di situs lain kemungkinan ditolak. Pakai login email jika tersedia.

## Build APK
- **GitHub Actions:** push folder ini ke repo baru, buka tab *Actions*, jalankan **Build APK**,
  lalu unduh artifact `AllMonitor-debug-apk`.
- **Lokal:** JDK 17 + Android SDK 34, lalu `./gradlew assembleDebug`.

## Pengaturan opsional
- `update.repo=pemilik/nama` di `gradle.properties` untuk pembaruan otomatis dari GitHub Releases.
- `space.properties` (`space.url`, `space.clientKey`) untuk server ruang Grup.
