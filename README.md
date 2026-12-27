<div align="center">

<img src="docs/brand.svg" alt="All Monitor" width="84" height="84">

# All Monitor

<p>
  <a href="https://github.com/akndrn001/all-monitor/actions/workflows/build.yml"><img alt="Build APK" src="https://img.shields.io/github/actions/workflow/status/akndrn001/all-monitor/build.yml?branch=main&label=build&logo=githubactions&logoColor=white"></a>
  <img alt="Version 0.1" src="https://img.shields.io/badge/version-0.1-0A55D9?style=flat">
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8%2B-3DDC84?style=flat&logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat&logo=jetpackcompose&logoColor=white">
  <img alt="AndroidX WebKit" src="https://img.shields.io/badge/AndroidX-WebKit-3DDC84?style=flat&logo=android&logoColor=white">
  <a href="LICENSE"><img alt="Apache License 2.0" src="https://img.shields.io/badge/license-Apache%202.0-blue.svg"></a>
</p>

<p><a href="README.md">🇮🇩 Bahasa Indonesia</a> · <a href="README.en.md">🇬🇧 English</a></p>

<p>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk"><img alt="Unduh APK terbaru" src="https://img.shields.io/badge/UNDUH%20APK-RILIS%20TERBARU-0A55D9?style=for-the-badge&logo=android&logoColor=white&labelColor=111827"></a>
</p>

<p><strong>Semua akun AI dalam satu aplikasi Android.</strong><br>
Kelola banyak akun, pindah dengan geser, pantau penggunaan perangkat, dan ajak AI berdiskusi di All Space.</p>

<p>
  <a href="#coba-sekarang">Mulai cepat</a> ·
  <a href="#fitur">Fitur</a> ·
  <a href="#arsitektur-singkat">Arsitektur</a> ·
  <a href="#cara-pakai">Cara pakai</a> ·
  <a href="#batasan-dan-kompatibilitas">Batasan</a> ·
  <a href="#privasi-dan-keamanan">Privasi &amp; keamanan</a> ·
  <a href="#pengembangan">Pengembangan</a> ·
  <a href="#lisensi-dan-merek">Lisensi</a>
</p>

</div>

---

![Ikhtisar All Monitor](docs/hero.id.svg)

<p align="center"><sub>Ilustrasi orisinal untuk dokumentasi, bukan tangkapan layar langsung aplikasi.</sub></p>

> [!IMPORTANT]
> **Perhatikan kompatibilitas login dan sesi.** Google membatasi login akun Google melalui WebView, sehingga tombol “Lanjutkan dengan Google” pada Gemini, Flow, atau layanan lain dapat ditolak. Isolasi sesi setiap akun juga bergantung pada dukungan fitur Multi-Profile dari Android System WebView di perangkat.

## Ringkasan

All Monitor adalah aplikasi Android berbasis Kotlin dan Jetpack Compose untuk mengelola beberapa akun layanan AI dari satu tempat. Setiap akun dibuka melalui WebView di dalam aplikasi; tidak ada server backend milik proyek ini.

| Bagian | Kegunaan |
| --- | --- |
| **Akun** | Menambahkan beberapa akun AI, memberi nama, mengganti avatar, berpindah dengan geser, serta mengaktifkan atau menonaktifkan akun. |
| **All Space** | Mengirim satu pesan ke beberapa AI yang dipilih dan menampilkan balasan mereka dalam satu ruang diskusi. |
| **Monitor** | Melihat penggunaan RAM perangkat, heap aplikasi, penyimpanan profil WebView, tab aktif, serta latensi pemeriksaan koneksi. |
| **Muse** | Membaca informasi kuota Weekly dan Additional dari halaman Muse ketika akun sudah login dan data dapat dikenali. |
| **Pengaturan** | Mengubah tema, efek suara kartu, pemantauan pesan latar, dan mengelola tab WebView yang sedang aktif. |

## Coba sekarang

1. Buka [halaman Releases](https://github.com/akndrn001/all-monitor/releases) pada repository ini.
2. Unduh file APK dari bagian **Assets** pada rilis yang tersedia.
3. Pasang APK di perangkat Android 8.0 (API 26) atau lebih baru.
4. Buka All Monitor, pilih platform AI, beri nama profil, lalu login melalui halaman yang tersedia.

Bila belum ada rilis yang tersedia, gunakan tab [Actions](https://github.com/akndrn001/all-monitor/actions) untuk melihat hasil build APK. Artifact Actions bersifat sementara dan berbeda dari file APK pada GitHub Releases.

## Fitur

### Pengelolaan akun

- Mendukung **13 platform AI**: Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity, Qwen, Kimi, Copilot, dan Manus.
- Setiap profil mempunyai nama, platform, avatar, riwayat penggunaan, dan status aktif/nonaktif.
- Kartu akun dapat digeser untuk berpindah dan dibuka langsung untuk melanjutkan sesi.
- Saklar **on/off** menghentikan WebView akun tanpa menghapus profil. Data login tetap disimpan selama sesi tidak direset atau dihapus.
- Profil akun dan metadata disimpan secara lokal di penyimpanan aplikasi.

### All Space

- Mengirim pesan ke beberapa akun AI yang aktif dalam satu ruang diskusi.
- Maksimal **6 peserta AI** dalam satu sesi.
- Peserta dapat membaca jawaban peserta lain dan menanggapi dalam putaran diskusi berikutnya.
- Lampiran mendukung foto, video, audio, dan dokumen: maksimal **5 file** dengan total **25 MB** per pesan.
- Informasi publik dari link YouTube, TikTok, atau Instagram dapat dibaca sebagai konteks. Aplikasi mengambil metadata halaman yang tersedia, bukan menonton atau mengunduh isi videonya.

### Monitoring perangkat

- **RAM HP:** pemakaian RAM perangkat secara keseluruhan.
- **Heap aplikasi:** memori heap proses All Monitor, bukan ukuran RAM WebView secara terpisah.
- **Penyimpanan profil:** perkiraan ukuran data WebView, cache, dan file aplikasi yang dihitung oleh aplikasi.
- **Tab aktif:** jumlah WebView yang sedang berjalan; Monitor menampilkan jumlahnya terhadap kapasitas 6 tab.
- **Koneksi:** pemeriksaan endpoint konektivitas <code>google.com/generate_204</code>; hasil latensi bukan pengukuran khusus server Muse.

### Integrasi Muse

- Membaca persentase pemakaian Weekly dan Additional bila data kuota tersedia.
- Menyimpan hasil pembacaan dan waktu sinkronisasi pada profil akun.
- Menampilkan badge pesan masuk serta pintasan halaman Chats, Search, dan Settings yang didukung oleh integrasi.

### Tampilan dan kenyamanan

- Tema terang, gelap, atau mengikuti pengaturan perangkat.
- Efek suara ringan saat kartu akun digeser.
- Pemantauan pesan latar pada WebView yang masih aktif.
- Pemeriksaan pembaruan melalui GitHub dapat diaktifkan dengan mengatur properti build <code>update.repo</code>.

## Arsitektur singkat

<pre><code>All Monitor (Android)
├── Jetpack Compose
│   ├── Accounts
│   ├── Monitor
│   ├── All Space
│   └── Settings
├── AccountRepository
│   └── Metadata profil dan preferensi lokal
├── MuseWebViewManager
│   └── Sesi WebView dan profil browser
├── AllSpace
│   └── Otomatisasi interaksi pada halaman AI
└── TelemetryCollector
    └── RAM, heap, storage, WebView, konektivitas</code></pre>

- **Antarmuka:** Jetpack Compose dan Material 3.
- **Sesi web:** Android WebView dengan AndroidX WebKit. Profil terisolasi digunakan jika perangkat mendukung <code>MULTI_PROFILE</code>.
- **Penyimpanan:** SharedPreferences dan direktori privat aplikasi; data sesi web dikelola oleh WebView.
- **All Space:** interaksi dilakukan pada halaman AI yang dibuka di perangkat. Pesan diteruskan langsung ke layanan AI terkait, bukan melalui server All Monitor.

## Cara pakai

### 1. Tambahkan akun

1. Tekan tombol tambah pada halaman Akun.
2. Pilih salah satu dari 13 platform AI.
3. Masukkan nama profil dan pilih tampilan avatar.
4. Tekan tombol untuk membuka halaman login, kemudian masuk menggunakan metode login yang didukung situs tersebut.

### 2. Kelola beberapa akun

- Geser kartu untuk berpindah akun.
- Buka kartu untuk masuk ke sesi WebView.
- Gunakan saklar on/off untuk menghentikan atau mengaktifkan pemuatan akun.
- Gunakan menu detail akun untuk mengganti nama, avatar, mengatur ulang sesi, atau menghapus profil.

**Catatan:** mengatur ulang sesi akan menghapus data login profil dan mengharuskan login ulang. Menghapus profil juga menghapus data sesi terkait dari perangkat.

### 3. Gunakan All Space

1. Aktifkan akun yang ingin diikutsertakan.
2. Buka tab **All Space**.
3. Pilih peserta yang tersedia dan tulis pesan.
4. Tambahkan lampiran bila diperlukan, lalu kirim.
5. Baca jawaban peserta dan lanjutkan putaran diskusi bila tersedia.

All Space hanya memasukkan akun yang aktif dan bukan Flow. Keberhasilan interaksi bergantung pada struktur halaman, status login, dan perubahan situs masing-masing penyedia.

### 4. Pantau perangkat

Buka tab **Monitor** untuk melihat RAM, heap aplikasi, penyimpanan WebView, jumlah akun aktif, serta status pemeriksaan koneksi. Gunakan tombol penyegaran untuk mengambil snapshot terbaru.

## Batasan dan kompatibilitas

| Kondisi | Dampak |
| --- | --- |
| Android di bawah 8.0 | Tidak didukung oleh konfigurasi aplikasi saat ini. |
| WebView tidak mendukung Multi-Profile | Isolasi cookie/sesi antar akun tidak dapat dijamin. |
| Login Google di WebView | Dapat ditolak oleh kebijakan Google. Gunakan metode login lain yang disediakan layanan. |
| Perubahan UI situs AI | Selektor dan otomatisasi All Space dapat berhenti bekerja sampai disesuaikan. |
| Pembatasan layanan AI | Beberapa penyedia dapat membatasi otomasi atau penggunaan akun melalui WebView. |
| Flow | Dapat dibuka sebagai akun, tetapi tidak disertakan sebagai peserta All Space. |
| Pembacaan kuota Muse | Dapat gagal jika halaman, endpoint, atau format data Muse berubah. |

> [!WARNING]
> All Space mengotomatisasi interaksi pada halaman web penyedia AI. Sebagian layanan mungkin membatasi otomasi dalam ketentuan mereka. Gunakan secara bertanggung jawab dan periksa ketentuan masing-masing layanan. Proyek ini tidak menjamin kompatibilitas permanen terhadap perubahan situs pihak ketiga.

## Privasi dan keamanan

- **Tidak ada backend proyek:** aplikasi tidak mengirim pesan melalui server milik All Monitor.
- **Sesi di perangkat:** cookie, profil browser, cache, dan metadata akun dikelola dalam penyimpanan privat aplikasi Android.
- **Tujuan pesan:** pesan dan lampiran yang dikirim melalui All Space diteruskan ke situs AI yang dipilih, sesuai akun yang sedang digunakan.
- **Metadata link:** fitur pembaca link mengambil informasi publik yang tersedia, seperti judul, pembuat, dan deskripsi; bukan isi video.
- **Izin Android:** aplikasi menggunakan akses internet, notifikasi, dan FileProvider untuk kebutuhan lampiran serta instalasi pembaruan.
- **Kredensial build:** jangan commit keystore, password, token, atau file rahasia ke repository. Gunakan GitHub Actions Secrets untuk kunci rilis.

Jangan memasukkan informasi rahasia ke layanan AI kecuali kamu memahami kebijakan privasi dan pengelolaan data penyedia tersebut.

## Pengembangan

### Persyaratan

- JDK 17
- Android SDK dengan platform Android 34
- Android Gradle Plugin dan dependensi yang ditetapkan pada konfigurasi proyek

### Menjalankan build lokal

<pre><code>git clone https://github.com/akndrn001/all-monitor.git
cd all-monitor

# Build APK debug
./gradlew assembleDebug

# Build APK release
./gradlew assembleRelease</code></pre>

Hasil APK berada di:

<pre><code>app/build/outputs/apk/debug/
app/build/outputs/apk/release/</code></pre>

Pada Windows, gunakan <code>gradlew.bat</code> sebagai pengganti <code>./gradlew</code>.

### Build dan rilis GitHub Actions

Workflow [Build APK](.github/workflows/build.yml) berjalan pada push dan dapat dijalankan manual melalui GitHub Actions.

- Build menghasilkan APK release dan mengunggahnya sebagai Actions artifact.
- Tag dengan awalan <code>v</code> menjalankan langkah penerbitan GitHub Release.
- Penerbitan release mensyaratkan GitHub Actions Secrets <code>KEYSTORE_BASE64</code> dan <code>KEYSTORE_PASSWORD</code> yang sesuai dengan konfigurasi workflow.
- Tanpa keystore tetap, build biasa menggunakan debug signing; workflow rilis akan menghentikan penerbitan agar APK rilis tidak memakai kunci sementara.

Untuk menerbitkan versi aplikasi <code>0.1</code> dari komputer yang memiliki clone repository, gunakan tag <code>v0.1</code> setelah kedua GitHub Actions Secrets di atas tersedia:

<pre><code>git tag -a v0.1 -m "All Monitor v0.1"
git push origin v0.1</code></pre>

Workflow kemudian membaca catatan dari <code>docs/release/v0.1.md</code> dan mengunggah <code>AllMonitor.apk</code> ke GitHub Releases.

Untuk pemeriksaan pembaruan dari dalam aplikasi, atur Gradle property berikut sesuai repository:

<pre><code>update.repo=akndrn001/all-monitor</code></pre>

Tanpa properti tersebut, pemeriksaan update dari dalam aplikasi tidak memiliki repository tujuan.

### Tech stack

| Teknologi | Peran |
| --- | --- |
| Kotlin | Bahasa pemrograman utama |
| Jetpack Compose | Antarmuka Android |
| Material 3 | Komponen UI |
| AndroidX WebKit | Dukungan fitur WebView modern dan Multi-Profile |
| Android WebView | Menjalankan situs layanan AI |
| Kotlin Coroutines | Tugas asinkron dan pengelolaan sesi |
| GitHub Actions | Build APK dan penerbitan rilis |

### Struktur repository

<pre><code>.
├── .github/
│   └── workflows/
│       └── build.yml
├── app/
│   ├── src/main/
│   │   ├── assets/
│   │   │   └── allspace.js
│   │   ├── java/com/allmonitor/app/
│   │   │   ├── ui/
│   │   │   ├── AccountRepository.kt
│   │   │   ├── AllSpace.kt
│   │   │   ├── GitHubUpdateManager.kt
│   │   │   ├── LinkReader.kt
│   │   │   ├── MainActivity.kt
│   │   │   ├── MuseWebViewManager.kt
│   │   │   └── TelemetryCollector.kt
│   │   └── res/
│   └── build.gradle.kts
├── docs/
│   ├── brand.svg
│   ├── hero.id.svg
│   ├── hero.en.svg
│   └── release/
├── gradle/
├── LICENSE
├── README.md
└── README.en.md</code></pre>

### Kontribusi

1. Fork repository dan buat branch untuk perubahan.
2. Pertahankan pemisahan modul UI, pengelolaan akun, WebView, dan monitoring.
3. Jalankan <code>./gradlew assembleDebug</code> sebelum mengirim pull request.
4. Sertakan langkah reproduksi untuk perbaikan bug dan jelaskan dampak perubahan terhadap sesi akun.

## Lisensi dan merek

Kode sumber All Monitor dirilis di bawah [Apache License 2.0](LICENSE). Nama dan logo platform AI merupakan merek dagang milik masing-masing pemiliknya. All Monitor adalah proyek independen dan tidak berafiliasi dengan penyedia layanan tersebut.

---

<div align="center">
  <sub>All Monitor — banyak akun AI, satu tempat.</sub>
</div>
