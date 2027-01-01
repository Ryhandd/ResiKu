# Changelog

## [1.0.0] - 2027-01-01

- Rilis pertama: lacak resi JNE, J&T, SiCepat, AnterAja, Ninja, Lion, ID Express, Paxel, dan kurir lain lewat Worker scraper (`https://resiku.ryhandd.workers.dev`), dengan nomor resi 6–40 huruf, angka, atau tanda hubung (mis. `JNAP-0061460488`).
- Beranda: kartu resi utama, jalur 6 tahap, riwayat per hari di Detail, cari nama/resi/kurir/kota, saring Semua/Aktif/Diterima/Masalah, tarik ke bawah untuk cek ulang, dan tempel dari clipboard.
- Widget 4×2, 4×1, 2×2 dengan tombol segarkan dan pratinjau live di Setelan → Widget beranda.
- Notifikasi saat status paket berubah (switch di Setelan) dan cek otomatis resi aktif tiap ±15 menit lewat JobScheduler, widget ikut diperbarui.
- Tema terang/gelap, salin resi, buka cekresi.com, bagikan, ubah nama, hapus resi selesai.
- Worker scraper sendiri di `worker/` (Cloudflare Workers, scope `courier-api`).
