<div align="center">

<img src="docs/brand.svg" alt="All Monitor" width="88" height="88">

# All Monitor

**Satu tempat untuk mengelola banyak akun AI dari Android dan Windows.**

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
  <a href="https://github.com/akndrn001/all-monitor/releases/download/hp-v0.1/AllMonitor.apk"><img alt="Unduh Android APK" src="https://img.shields.io/badge/UNDUH-ANDROID%20APK-0A55D9?style=for-the-badge&logo=android&logoColor=white&labelColor=111827"></a>
  <a href="https://github.com/akndrn001/all-monitor/releases/download/pc-v0.1/AllMonitor-Setup.exe"><img alt="Unduh installer Windows" src="https://img.shields.io/badge/UNDUH-WINDOWS%20INSTALLER-0078D4?style=for-the-badge&logo=windows&logoColor=white&labelColor=111827"></a>
</p>
<p>
  <a href="https://github.com/akndrn001/all-monitor/releases">Semua rilis</a>
</p>

</div>

---

![Ikhtisar All Monitor](docs/hero.id.svg)

<p align="center"><sub>Ilustrasi dokumentasi, bukan tangkapan layar langsung aplikasi.</sub></p>

## Tentang

All Monitor adalah aplikasi multi-platform untuk membuka dan mengelola beberapa akun layanan AI dalam satu antarmuka. Aplikasi tersedia dalam dua edisi:

| Edisi | Teknologi | Sistem minimum | Paket |
| --- | --- | --- | --- |
| **Android** | Kotlin, Jetpack Compose, Android WebView | Android 8.0 (API 26) | APK |
| **Windows PC** | C#, WPF, WebView2 | Windows 10/11 64-bit | Installer EXE |

Kedua edisi berjalan secara mandiri. Data akun dan sesi browser disimpan secara lokal pada perangkat masing-masing; sesi tidak disinkronkan otomatis antara Android dan PC. Proyek ini tidak mengoperasikan backend untuk meneruskan pesan pengguna.

## Unduh dan instal

### Android

1. Unduh [AllMonitor.apk](https://github.com/akndrn001/all-monitor/releases/download/hp-v0.1/AllMonitor.apk).
2. Pasang di perangkat Android 8.0 atau lebih baru.
3. Buka aplikasi, tambahkan platform AI, lalu masuk ke akun.

### Windows PC

**Installer (disarankan)**

1. Unduh [AllMonitor-Setup.exe](https://github.com/akndrn001/all-monitor/releases/download/pc-v0.1/AllMonitor-Setup.exe).
2. Jalankan installer dan pilih drive serta folder penyimpanan data.
3. Selesaikan pemasangan, buka All Monitor, lalu tambahkan akun.


Windows memerlukan WebView2 Runtime. Komponen ini umumnya sudah tersedia pada Windows modern; bila belum, pasang [Microsoft Edge WebView2 Runtime](https://developer.microsoft.com/microsoft-edge/webview2/). Aplikasi PC belum memiliki tanda tangan kode digital, sehingga Windows SmartScreen mungkin menampilkan peringatan. Setiap paket PC dipindai Microsoft Defender dalam workflow build.

Untuk memperbarui edisi PC, tutup aplikasi lalu jalankan installer terbaru. Folder data yang dipilih tetap dipertahankan. Saat uninstall, pengguna dapat memilih apakah data akun ikut dihapus atau disimpan.

## Fitur

### Pengelolaan akun

- Mendukung 13 platform: **Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity, Qwen, Kimi, Copilot, dan Manus**.
- Setiap akun memiliki profil dan sesi browser tersendiri.
- Tambah, ubah nama, urutkan, aktifkan/nonaktifkan, reset sesi, atau hapus profil.
- Akun yang dinonaktifkan tidak perlu dihapus; data login dipertahankan sampai sesi direset atau profil dihapus.

### Fitur khusus Windows

- Beberapa akun dapat dibuka bersamaan dalam tampilan terbagi.
- Urutkan akun dengan drag-and-drop.
- Pintasan keyboard: `Ctrl+1…9` untuk memilih akun dan `Ctrl+K` untuk mencari.
- Pengaturan zoom untuk setiap jendela akun.
- Mode terang, gelap, atau mengikuti tema Windows.
- Pilih lokasi folder data, termasuk drive selain C:.
- Pengelola cache, unduhan, serta opsi reset dan uninstall.

### Monitoring dan Muse

- **Android:** monitor RAM perangkat, heap aplikasi, perkiraan penyimpanan profil WebView, tab aktif, dan latensi pemeriksaan koneksi.
- **Windows:** monitor jumlah halaman yang berjalan, penggunaan memori aplikasi, ukuran folder data, serta status akun.
- **Muse:** membaca informasi kuota Weekly dan Additional/Permanen ketika format data tersedia, serta menyimpan waktu sinkronisasi.

Angka monitoring pada Android dan Windows berasal dari sumber pengukuran yang berbeda. Latensi koneksi adalah pemeriksaan konektivitas, bukan pengukuran khusus server penyedia AI.

## Catatan kompatibilitas

- Login Google melalui WebView dapat ditolak oleh kebijakan Google. Gunakan metode login lain yang disediakan layanan.
- Isolasi cookie/session pada Android bergantung pada dukungan fitur Multi-Profile dari Android System WebView.
- Edisi Windows memerlukan WebView2 Runtime.
- Situs AI dapat mengubah halaman atau mekanisme login sehingga fitur tertentu perlu diperbarui.
- Pembacaan kuota Muse dapat gagal jika halaman, endpoint, atau struktur datanya berubah.
- Batas penggunaan, fitur, dan ketersediaan layanan AI mengikuti kebijakan masing-masing penyedia.

## Privasi dan keamanan

- Profil, preferensi, cookie, cache, dan sesi browser dikelola di penyimpanan lokal aplikasi.
- Tidak ada server backend All Monitor yang menjadi perantara percakapan pengguna dengan layanan AI.
- Data di Android dan PC terpisah dan tidak dikirim untuk sinkronisasi oleh aplikasi.
- Reset sesi atau menghapus profil dapat menghapus data login yang terkait. Pastikan memahami konfirmasi sebelum melanjutkan.
- Jangan memasukkan kata sandi, token, atau informasi rahasia ke layanan AI yang tidak dipercaya.

## Pengembangan

### Struktur repository

```text
.
├── .github/
│   ├── pc-test/                 # Uji otomatis aplikasi Windows
│   └── workflows/
│       ├── android.yml          # Build dan rilis APK
│       └── pc.yml               # Build dan rilis Windows
├── android/                     # Aplikasi Android
├── pc/
│   ├── AllMonitor/              # Aplikasi Windows
│   │   ├── ui/                  # Antarmuka HTML/CSS/JavaScript
│   │   ├── MainWindow.cs
│   │   └── Data.cs
│   └── Setup/                   # Installer Windows
├── docs/
├── LICENSE
├── README.md
└── README.en.md
```

### Build Android

Persyaratan: JDK 17 dan Android SDK sesuai konfigurasi proyek.

```bash
git clone https://github.com/akndrn001/all-monitor.git
cd all-monitor/android
./gradlew assembleDebug
./gradlew assembleRelease
```

### Build Windows

Persyaratan: Windows, .NET 8 SDK, dan dependensi proyek.

```powershell
git clone https://github.com/akndrn001/all-monitor.git
cd all-monitor
dotnet build pc/AllMonitor/AllMonitor.csproj -c Release -o out/AllMonitor
```

Workflow Windows membangun installer EXE, menjalankan uji aplikasi/installer, dan memindai installer dengan Microsoft Defender.

### Build dan rilis melalui tag

Setiap platform memiliki tag dan GitHub Release sendiri:

- **HP:** tag `hp-vX.Y`, berisi satu file aplikasi `AllMonitor.apk`.
- **PC:** tag `pc-vX.Y`, berisi satu file installer `AllMonitor-Setup.exe`.
- Workflow Android memerlukan GitHub Actions Secrets `KEYSTORE_BASE64` dan `KEYSTORE_PASSWORD` untuk menerbitkan APK release.
- Workflow PC membangun dan menguji installer Windows sebelum mengunggahnya ke rilis PC.
- Build dari branch `main` menghasilkan Actions artifact untuk pengujian, bukan mengganti berkas pada rilis stabil.

Rilis awal tersedia pada tag [hp-v0.1](https://github.com/akndrn001/all-monitor/releases/tag/hp-v0.1) untuk Android dan [pc-v0.1](https://github.com/akndrn001/all-monitor/releases/tag/pc-v0.1) untuk Windows. Masing-masing halaman rilis hanya menyediakan file aplikasi untuk platform tersebut.

## Lisensi dan merek dagang

Kode sumber All Monitor dirilis di bawah [Apache License 2.0](LICENSE). Nama dan logo platform AI merupakan merek dagang milik pemiliknya masing-masing. All Monitor adalah proyek independen dan tidak berafiliasi dengan penyedia layanan tersebut.

---

<div align="center">
  <sub>All Monitor — banyak akun AI, satu tempat.</sub>
</div>
