<div align="center">

<img src="docs/brand.svg" alt="All Monitor" width="84" height="84">

# All Monitor

<p><a href="https://github.com/akndrn001/all-monitor/actions/workflows/build.yml"><img alt="Build APK" src="https://img.shields.io/github/actions/workflow/status/akndrn001/all-monitor/build.yml?branch=main&label=build&logo=githubactions&logoColor=white"></a>
  <a href="https://github.com/akndrn001/all-monitor/releases/latest"><img alt="rilis" src="https://img.shields.io/github/v/release/akndrn001/all-monitor?label=rilis&color=0A55D9"></a>
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white">
  <a href="LICENSE"><img alt="Apache 2.0" src="https://img.shields.io/badge/license-Apache%202.0-blue.svg"></a></p>

<p><a href="README.md">🇮🇩 Bahasa Indonesia</a> · <a href="README.en.md">🇬🇧 English</a></p>

<p><strong>Semua asisten AI-mu dalam satu aplikasi.</strong><br>
Pakai banyak akun, pindah dengan geser, dan ajak AI berdiskusi di All Space.</p>

<p><a href="https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk"><img alt="Unduh APK" src="https://img.shields.io/badge/Unduh%20APK-0A55D9?style=for-the-badge&logo=android&logoColor=white"></a></p>

<p>
  <a href="#unduh-dan-pasang">Unduh</a> ·
  <a href="#fitur">Fitur</a> ·
  <a href="#cara-pakai">Cara pakai</a> ·
  <a href="#batasan-dan-privasi">Batasan</a> ·
  <a href="#pengembangan">Pengembangan</a> ·
  <a href="#lisensi-dan-merek">Lisensi</a>
</p>

</div>

---

![Ikhtisar All Monitor](docs/hero.id.svg)

<p align="center"><sub>Ilustrasi untuk dokumentasi, bukan tangkapan layar aplikasi.</sub></p>

## Unduh dan pasang

1. Unduh [**AllMonitor.apk**](https://github.com/akndrn001/all-monitor/releases/latest/download/AllMonitor.apk), atau pilih versi lain di [halaman Releases](https://github.com/akndrn001/all-monitor/releases).
2. Buka file APK di HP, lalu izinkan pemasangan dari sumber tersebut bila diminta.
3. Buka **All Monitor** dan tambahkan akun pertamamu.

Butuh Android 8.0 ke atas. Kalau sebelumnya memasang APK uji coba dari tab Actions dengan kunci berbeda, hapus dulu aplikasi lama sekali saja.

## Fitur

| Fitur | Keterangan |
| --- | --- |
| **13 platform AI** | Muse, Claude, Gemini, ChatGPT, Dola, Flow, Grok, DeepSeek, Perplexity, Qwen, Kimi, Copilot, Manus. |
| **Banyak akun** | Tiap akun punya sesi WebView sendiri (di perangkat yang mendukung multi-profil). |
| **Saklar on/off** | Akun yang dimatikan tidak dimuat dan tidak berjalan di latar. Login tetap tersimpan. |
| **All Space** | Ruang diskusi: maksimal 6 AI yang menyala saling membaca dan membalas pesan. |
| **Lampiran** | Foto, video, audio, atau dokumen, maksimal 5 file dengan total 25 MB. |
| **Baca link** | Judul, pembuat, dan deskripsi publik dari link YouTube, TikTok, atau Instagram ikut dikirim ke AI. |
| **Monitor** | Pantau RAM, penyimpanan, dan tab yang sedang berjalan. |
| **Tema** | Terang, gelap, atau mengikuti perangkat. |
| **Khusus Muse** | Sinkron kuota token, badge pesan masuk, dan pintasan Chats, Search, Settings. |

## Cara pakai

1. Tekan tombol tambah, lalu pilih asisten AI.
2. Beri nama akun, kemudian login di halaman yang terbuka.
3. Geser kartu untuk pindah akun, tekan **Buka** untuk masuk.
4. Nyalakan akun yang ingin ikut berdiskusi, lalu buka **All Space** dan tulis pesanmu.

## Batasan dan privasi

> [!IMPORTANT]
> All Space bekerja dengan mengetik pesan ke halaman tiap AI di HP-mu dan membaca balasannya. Fitur ini bisa berhenti bekerja kalau tampilan situs berubah, dan sebagian layanan membatasi otomatisasi di ketentuan mereka. Gunakan dengan tanggung jawabmu sendiri.

- Google tidak mengizinkan login akun Google di dalam WebView. Gemini, Flow, dan tombol "Lanjutkan dengan Google" kemungkinan ditolak. Pakai login email bila tersedia.
- Flow tidak ikut All Space karena bukan asisten obrolan.
- Isi video tidak ditonton, hanya informasi publiknya yang dibaca. Instagram sering menutup aksesnya.
- All Space tidak memakai server milik proyek ini. Pesan dan lampiran dikirim ke layanan AI yang kamu nyalakan.

## Pengembangan

Butuh JDK 17 dan Android SDK 34.

```bash
./gradlew assembleRelease
```

GitHub Actions membangun APK pada setiap push. Tag berawalan `v` membuat rilis otomatis. Untuk tanda tangan tetap, isi secret `KEYSTORE_BASE64` dan `KEYSTORE_PASSWORD`. Jangan pernah commit file kunci ke repo.

## Lisensi dan merek

Kode dirilis di bawah [Apache License 2.0](LICENSE). Nama dan logo asisten AI adalah merek milik masing-masing pemiliknya. All Monitor adalah proyek independen dan tidak berafiliasi dengan penyedia layanan tersebut.

---

<div align="center">
  <sub>All Monitor — banyak akun AI, satu tempat.</sub>
</div>
