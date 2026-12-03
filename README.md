# Aplikasi Kasir (POS) Desktop - Toko Sinar Mart

Aplikasi Point of Sale (POS) berbasis Java Swing untuk Toko Sinar Mart dengan implementasi pemrograman berorientasi objek (OOP), validasi aturan bisnis, cetak struk .txt, serta sinkronisasi transaksi offline-to-online menggunakan kunci unik (UUID) agar bebas dari pencatatan ganda.

## Fitur Utama
- Manajemen Shift Kasir: Buka shift dengan modal awal (maksimal 1 shift aktif per kasir) dan tutup shift dengan perhitungan selisih uang fisik laci.
- Transaksi & Diskon Otomatis: Nomor transaksi berurutan (TRX-yyyymmdd-nnnn), cek/kurangi stok otomatis, dan diskon 5% khusus total belanja di atas Rp100.000.
- Pembayaran & Struk: Mendukung metode Tunai, QRIS, dan Transfer, serta pratinjau dan simpan struk format .txt satu kali.
- Sinkronisasi Offline-to-Online: Menyimpan antrean ke output/transaksi_lokal.json saat jaringan terputus dan mengirim ulang secara idempoten saat kembali online.

## Cara Menjalankan Aplikasi
1. Pastikan Java (JDK 11 atau lebih baru) sudah terpasang.
2. Jalankan perintah: java -jar TokoSinarMartPOS.jar atau jalankan sinarmart.ui.KasirAppGUI melalui IDE.

## Pengerjaan Proyek
- Pengembang (Mandiri): Razin Rifqy Ramadhan (XI RPL) - Perancangan kelas OOP, logika validasi aturan bisnis, antarmuka GUI Java Swing, mekanisme sinkronisasi server, dan pengujian unit test.
