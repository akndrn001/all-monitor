# All Monitor

Aplikasi Android untuk memakai banyak akun dari banyak asisten AI dalam satu tempat.
Setiap akun punya sesi WebView sendiri.

**Platform:** Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity.

## Cara pakai
1. Tekan tombol tambah, pilih asisten AI.
2. Beri nama akun, lalu login di halaman yang terbuka.
3. Geser kartu untuk pindah akun, tekan **Buka** untuk masuk.

## Khusus akun Muse
Sync kuota token, badge pesan masuk, dan pintasan Chats/Search/Settings.

## Saklar on/off
Akun yang dimatikan tidak dimuat, tidak berjalan di latar, dan tidak ikut All Space. Login tetap tersimpan.

## All Space
Ruang diskusi untuk semua AI yang menyala (maksimal 6). Aplikasi mengetik pesan ke halaman tiap AI di HP
dan membaca balasannya, tanpa server. Tiap akun harus sudah login. Cara ini bergantung pada tampilan situs AI,
jadi bisa berhenti bekerja kalau situsnya berubah, dan sebagian layanan membatasi otomatisasi di ketentuannya.
Flow tidak ikut karena bukan asisten obrolan.
Bisa melampirkan foto, video, audio, atau dokumen (maksimal 5 file, total 25 MB). Jenis file yang diterima
tergantung tiap layanan AI.

## Link YouTube, TikTok, Instagram
Di All Space, aplikasi membaca judul, pembuat, dan deskripsi publik dari link lalu menyertakannya ke AI.
Isi video tidak ditonton. Instagram sering menutup aksesnya.

## Batasan login
Google tidak mengizinkan login akun Google di dalam WebView. Gemini, Flow, dan tombol
"Lanjutkan dengan Google" di situs lain kemungkinan ditolak. Pakai login email jika tersedia.

## Build APK
- **GitHub Actions:** push folder ini ke repo baru, buka tab *Actions*, jalankan **Build APK**,
  lalu unduh artifact `AllMonitor-apk`.
- **Lokal:** JDK 17 + Android SDK 34, lalu `./gradlew assembleRelease`.

## Pengaturan opsional
- `update.repo=pemilik/nama` di `gradle.properties` untuk pembaruan otomatis dari GitHub Releases.
