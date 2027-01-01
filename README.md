<div align="center">

<img src="docs/logo.svg" width="96" alt="Logo ResiKu">

# ResiKu

**Pelacak resi Android dengan widget, semua kurir dalam satu layar**

Pantau paket langsung dari layar beranda, tanpa akun, tanpa biaya,<br>dan tanpa membuka aplikasi kurir satu per satu.

[![Release](https://img.shields.io/github/v/release/Ryhandd/ResiKu?style=for-the-badge&color=076274&labelColor=0b0f14)](https://github.com/Ryhandd/ResiKu/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Ryhandd/ResiKu/total?style=for-the-badge&color=076274&labelColor=0b0f14)](https://github.com/Ryhandd/ResiKu/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/Ryhandd/ResiKu/build.yml?style=for-the-badge&labelColor=0b0f14&label=build)](https://github.com/Ryhandd/ResiKu/actions/workflows/build.yml)
![Android](https://img.shields.io/badge/Android-8.0%2B-3ddc84?style=for-the-badge&logo=android&logoColor=white&labelColor=0b0f14)
![License](https://img.shields.io/badge/license-MIT-a9b5c1?style=for-the-badge&labelColor=0b0f14)

[**Download APK**](https://github.com/Ryhandd/ResiKu/releases/latest) · [Changelog](CHANGELOG.md) · [Laporkan masalah](https://github.com/Ryhandd/ResiKu/issues)

<br>

<img src="docs/preview.png" width="100%" alt="Pratinjau widget ResiKu 4×2, 4×1, dan 2×2 mode terang dan gelap">

<sub>Ilustrasi desain. Tampilan asli mengikuti tema yang dipilih di Setelan.</sub>

</div>

---

## Daftar isi

[Fitur](#fitur) · [Instalasi](#instalasi) · [Penggunaan](#penggunaan) · [Kurir](#kurir-yang-didukung) · [Cara kerja](#cara-kerja) · [Server sendiri](#server-scraper-sendiri) · [Privasi](#izin-dan-privasi) · [Batasan](#batasan) · [FAQ](#faq) · [Development](#development)

## Fitur

| | Fitur | Keterangan |
|---|---|---|
| 📦 | **Banyak resi** | Tambah beberapa nomor sekaligus, atau tempel dari clipboard dengan satu tombol. |
| 🛤️ | **Jalur 6 tahap** | Resi dibuat → diambil → di gudang → dalam pengantaran → menuju alamat → diterima. |
| 🧩 | **3 ukuran widget** | 4×2 (jalur + 2 resi aktif lain), 4×1 (ringkas), 2×2 (kecil), dengan tombol segarkan. Pratinjau bisa dilihat di **Setelan → Widget beranda**. |
| 🔔 | **Notifikasi status** | Diberi tahu kalau status paket berubah, walaupun aplikasi sedang tidak dibuka. Bisa dimatikan di Setelan. |
| ⏱️ | **Cek otomatis tiap ±15 menit** | Resi aktif dicek di latar lewat JobScheduler, lalu widget ikut diperbarui. |
| 🔎 | **Cari dan saring** | Cari berdasarkan nama, resi, kurir, atau kota. Saring: Semua, Aktif, Diterima, Masalah. |
| 🔄 | **Tarik untuk segarkan** | Tarik layar Beranda ke bawah untuk mengecek ulang semua resi aktif sekaligus. |
| 🗓️ | **Riwayat per hari** | Kejadian dari kurir dikelompokkan per tanggal, yang terbaru ditandai. |
| 📍 | **Kota asal dan tujuan** | Dibaca dari teks riwayat kurir jika tersedia (`[Jakarta]`, `to Manado`). |
| 🎨 | **Tema terang dan gelap** | Ikut HP, selalu terang, atau selalu gelap, dengan palet Material You. |
| 📤 | **Salin dan bagikan** | Salin resi, bagikan status, atau buka di cekresi.com. |
| 🪶 | **Ringan** | Kotlin + View klasik. Tanpa AndroidX, Compose, atau library pihak ketiga. |

## Instalasi

1. Download `ResiKu-vX.Y.Z.apk` dari [Releases](https://github.com/Ryhandd/ResiKu/releases/latest).
2. Buka file APK. Izinkan **Instal aplikasi tidak dikenal** jika diminta.
3. Buka ResiKu, tempel nomor resi (6–40 huruf, angka, atau tanda hubung) di kolom bawah Beranda, lalu tekan **Cek**.
4. Untuk widget: tahan layar beranda → **Widget** → **ResiKu** → pilih ukuran.

Alamat Worker bawaan (`https://resiku.ryhandd.workers.dev`) sudah terisi. Untuk memakai Worker sendiri, ganti di **Setelan → Server**, lalu tekan **Tes sambungan**.

> Setiap versi ditandatangani dengan kunci rilis yang sama, jadi update bisa langsung menimpa versi lama.

## Penggunaan

| Layar | Isi |
|---|---|
| **Beranda** | Kartu resi utama (jalur, status, asal → rumah), kolom cari, saring Semua/Aktif/Diterima/Masalah, resi aktif lain, bagian "Selesai", dan kolom tambah resi. |
| **Detail resi** | Jalur vertikal, status, kota asal dan tujuan, riwayat per hari, salin, buka web, bagikan, ubah nama, hapus. |
| **Setelan** | Alamat Worker dan tes sambungan, tema, notifikasi status, pratinjau widget 4×2/4×1/2×2, hapus resi yang sudah selesai. |

- Tombol di kolom input berubah sesuai isinya: **Tempel** saat kosong, **Cek** saat terisi.
- Saat aplikasi dibuka, resi aktif yang terakhir dicek lebih dari 5 menit lalu akan dicek ulang. Resi yang sudah diterima tidak dicek lagi.
- Layar Detail memperbarui status saat dibuka. Gunakan **Cek sekarang** untuk mengulang.
- Tarik ke bawah di Beranda atau tekan ikon segarkan di kartu utama untuk mengecek ulang semua resi aktif.
- Notifikasi muncul kalau status paket berubah (tahap, gagal, atau keterangan kurir). Di Android 13+ izin notifikasi diminta saat pertama kali menambah resi.

## Kurir yang didukung

Data diambil dari cekresi.com lewat Worker (`worker/`), sehingga kurir yang dikenal cekresi.com ikut didukung.

| Status | Kurir |
|---|---|
| Diuji ke cekresi.com dengan resi asli | J&T Express |
| Diuji ke cekresi.com lewat Worker | JNE Express |
| Belum diuji | SiCepat, AnterAja, Ninja Xpress, Lion Parcel, ID Express, Paxel |

## Cara kerja

```mermaid
flowchart LR
    A[Aplikasi / Widget] --> B[Worker ResiKu]
    B --> C[cekresi.com]
    C --> B
    B -- JSON: status, tahap, riwayat --> A
    A --> D[(SharedPreferences)]
    D --> E[Beranda / Detail / Widget]
```

Aplikasi memanggil `GET /api/track/<resi>`. Worker mengambil halaman cekresi.com, memecah HTML-nya, lalu mengembalikan JSON ringkas:

```json
{
  "ok": true,
  "data": {
    "courier": "J&T Express",
    "trackingNumber": "JP4277832672",
    "status": "On Process",
    "stage": 2,
    "failed": false,
    "city": "Jakarta",
    "history": [{ "time": "27 Oct 2026 13:30", "description": "...", "stage": 2, "key": true }]
  }
}
```

Tahap pengiriman ditentukan oleh `normalize.js` di Worker. Jika teks kurir berubah, cukup perbarui Worker tanpa merilis ulang APK.

## Server scraper sendiri

Worker berjalan di Cloudflare Workers (paket gratis: 100.000 request per hari).

```sh
cd worker
npm install
npx wrangler dev            # jalankan di lokal
npx wrangler deploy         # terbit ke https://resiku.<akun>.workers.dev
node test/worker.test.mjs   # unit test parser
```

| Endpoint | Respons |
|---|---|
| `GET /api/track/<resi>` | Data resi dalam format di atas |
| `GET /api/health` | `{ "ok": true, "service": "resiku" }` |

Alamat bawaan ditanam saat build lewat `-PresikuApiBase=https://...` atau variabel `RESIKU_API_BASE`. Jika keduanya kosong, dipakai `https://resiku.ryhandd.workers.dev`. Pengguna tetap bisa mengubahnya di **Setelan**.

## Izin dan privasi

Izin yang dipakai: `INTERNET` untuk mengambil data resi lewat Worker, `POST_NOTIFICATIONS` (Android 13+) untuk notifikasi status, dan `RECEIVE_BOOT_COMPLETED` agar jadwal cek otomatis tetap jalan setelah HP dinyalakan ulang. Tidak ada izin lokasi, kontak, atau SMS. Daftar resi disimpan di HP, dan nomor resi dikirim ke Worker saat dicek.

## Batasan

- **Bergantung pada cekresi.com.** Jika halamannya berubah atau aksesnya diblokir, parser di Worker perlu diperbarui.
- **Bisa kena rate limit** jika dipanggil terlalu sering. Karena itu cek otomatis di latar dibatasi ±15 menit sekali dan resi yang baru dicek dalam 10 menit tidak diulang.
- **Tahap pengiriman adalah perkiraan** dari kata kunci di riwayat kurir. Kejadian asli selalu tersedia di Detail.
- **Kota tidak selalu terisi**, karena tidak semua kurir menyebutkannya.

## FAQ

<details>
<summary>Apakah harus punya Worker sendiri?</summary>

Tidak. Worker bawaan gratis dipakai. Jika sedang ramai atau diblokir, terbitkan folder `worker/` di akun Cloudflare sendiri, lalu ganti alamatnya di **Setelan → Server**.

</details>

<details>
<summary>Status di widget tidak berubah.</summary>

Tekan ikon segarkan di widget, atau tarik Beranda ke bawah. Widget juga diperbarui tiap kali aplikasi selesai mengecek dan oleh cek otomatis latar (±15 menit). Kalau widget belum pernah muncul di daftar Widget, pastikan aplikasi pernah dibuka sekali setelah dipasang.

</details>

<details>
<summary>Berapa lama riwayat resi disimpan?</summary>

Selama aplikasi terpasang. Resi yang sudah diterima pindah ke bagian "Selesai" dan bisa dihapus lewat **Setelan → Hapus resi yang sudah selesai**.

</details>

<details>
<summary>Resi atau kurir saya tidak terbaca.</summary>

Cek nomor yang sama di [cekresi.com](https://cekresi.com/?noresi=). Jika di sana terbaca tetapi di ResiKu tidak, kirim contohnya lewat [Issues](https://github.com/Ryhandd/ResiKu/issues).

</details>

## Development

### Struktur proyek

```
app/src/
├── main/java/com/ryhandd/resiku/
│   ├── core/
│   │   ├── Model.kt          # Track, Event, Waktu (parser dan pengelompokan tanggal)
│   │   ├── Store.kt          # SharedPreferences + JSON
│   │   ├── Api.kt            # klien HTTP ke Worker (HttpURLConnection)
│   │   ├── Notif.kt          # notifikasi perubahan status
│   │   └── CekJob.kt         # cek otomatis berkala (JobScheduler)
│   ├── ResiApp.kt            # Application: kanal notifikasi + jadwal cek
│   ├── ui/
│   │   ├── MainActivity.kt
│   │   ├── DetailActivity.kt
│   │   ├── SettingsActivity.kt
│   │   ├── Jalur.kt          # view jalur 6 tahap (horizontal dan vertikal)
│   │   ├── TarikScrollView.kt # tarik ke bawah untuk segarkan
│   │   └── Ui.kt             # tema, widget bantu, inset
│   └── widget/ResiWidget.kt  # provider widget 4×2, 4×1, 2×2 + pratinjau di Setelan
└── test/.../CoreTest.kt
worker/
├── src/
│   ├── index.js              # routing /api/track, /api/health
│   ├── cekresi.js            # ambil dan pecah halaman cekresi.com
│   ├── cipher.js             # dekripsi payload cekresi
│   └── normalize.js          # aturan tahap pengiriman dan kota
└── test/                     # unit test Worker + fixture
desain/                       # skrip dan pratinjau desain
```

### Build

Butuh JDK 17 dan Android SDK 36.

```sh
./gradlew :app:testDebugUnitTest   # unit test
./gradlew :app:assembleDebug       # app/build/outputs/apk/debug/
./gradlew :app:assembleRelease     # app/build/outputs/apk/release/
```

Tanpa `keystore.properties`, build release ditandatangani dengan kunci debug. Alamat Worker bisa diisi saat build:

```sh
./gradlew :app:assembleRelease -PresikuApiBase=https://resiku.namamu.workers.dev
```

### Rilis

Rilis dibuat otomatis oleh [GitHub Actions](.github/workflows/build.yml).

1. Tambahkan catatan versi di [`CHANGELOG.md`](CHANGELOG.md) dengan judul `## [X.Y.Z] - YYYY-MM-DD`.
2. Jalankan `git tag vX.Y.Z && git push origin vX.Y.Z`.
3. Workflow menjalankan tes, membangun APK bertanda tangan, lalu menerbitkan rilis berisi APK dan checksum SHA-256.

| Nama | Jenis | Keterangan |
|---|---|---|
| `RESIKU_KEYSTORE_B64` | Secret | Keystore rilis (base64) |
| `RESIKU_KEYSTORE_PASSWORD` | Secret | Password keystore |
| `RESIKU_KEY_ALIAS` | Secret | Alias kunci |
| `RESIKU_KEY_PASSWORD` | Secret | Password kunci |
| `RESIKU_API_BASE` | Variabel (opsional) | Alamat Worker bawaan |

## Lisensi

[MIT](LICENSE) © 2026 Ryhandd

---

<div align="center">

Dibuat oleh **[Ryhandd](https://github.com/Ryhandd)** · Kalau ResiKu membantu, beri bintang di repo ini.

</div>
