# Rekit

Aplikasi Android pencatat penjualan dan stok untuk UMKM, mengikuti desain Stitch.

## Menjalankan
1. Android Studio > Open > pilih folder ini.
2. Tunggu Gradle Sync, lalu Run pada emulator atau HP (Android 8.0 ke atas).

Akun contoh: `kasir@kedaikopi.id` / `rekit2026`

## Struktur
- `app/src/main/java/id/rekit/app/MainActivity.java`: WebView, tombol kembali, simpan cadangan, pemilih tanggal Laporan.
- `app/src/main/assets/www/`: antarmuka hasil build (HTML, CSS, JS, font, ikon).
- `web/`: sumber antarmuka. `index.html` dan `app.js` bisa disalin langsung ke `assets/www`.
  Jika menambah kelas Tailwind baru, `app.css` harus di-build ulang:

      npx tailwindcss@3 -c web/tailwind.config.js -i web/input.css -o /tmp/app.css

  `assets/www/app.css` = blok `@font-face` yang sudah ada + hasil build tersebut.
  (Perlu paket `@tailwindcss/forms`.)

## Batasan
- Data disimpan lokal di perangkat; belum ada server.
- Tombol Google hanya simulasi (belum memakai Google Sign-In).
- Cetak struk Bluetooth belum tersambung; sakelarnya hanya disimpan.
- Produk dan riwayat penjualan awalnya kosong. Isi produk di Kelola Produk, lalu catat lewat tombol Input Penjualan.
