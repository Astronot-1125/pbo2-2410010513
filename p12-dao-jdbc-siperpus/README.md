# P12: Integrasi GUI dan Database dengan DAO (SiPerpus)

- **Nama**: Muhammad Azka Arota Faslah
- **NPM**: 2410010513
- **Kelas**: 5C Regular Pagi
- **Mata Kuliah**: Pemrograman Berbasis Objek 2 (PBO 2)

## Ringkasan Proyek

Proyek `p12-dao-jdbc-siperpus` mengintegrasikan aplikasi GUI Swing SiPerpus dari Pertemuan 10 dengan database MySQL (`pbo2_perpustakaan`) menggunakan pola **DAO (Data Access Object)** dan **JDBC** (`PreparedStatement`). Seluruh file tampilan (`PanelBuku`, `DialogBuku`, `JendelaBuku` beserta file `.form` NetBeans) dan `BukuTableModel` tetap tidak berubah.

### Cara Menjalankan

1. Pastikan MySQL (Laragon) aktif dan database `pbo2_perpustakaan` sudah dibuat menggunakan `database/pbo2_perpustakaan.sql`.
2. Salin `config.example.properties` menjadi `config.properties` dan sesuaikan `db.url`, `db.user`, serta `db.password`.
3. Buka proyek `p12-dao-jdbc-siperpus` di Apache NetBeans lalu jalankan `AplikasiBuku.java`.

---

## Jawaban Eksperimen Praktikum 6

### 1. Tambahkan satu buku, tutup aplikasi, lalu jalankan lagi. Bandingkan dengan perilaku aplikasi Pertemuan 10.
Buku yang baru ditambahkan tetap tersimpan dan langsung tampil kembali di tabel saat aplikasi dijalankan ulang. Hal ini berbeda dengan Pertemuan 10 yang menggunakan `BukuDaoMemori` (penyimpanan sementara di RAM/List), di mana setiap data yang ditambahkan akan hilang saat aplikasi ditutup dan kembali ke daftar contoh awal ketika dibuka lagi. Dengan `BukuDaoJdbc`, data disimpan secara persisten di tabel `buku` pada database MySQL.

### 2. Pilih buku `PBO-001` lalu klik Hapus. Mengapa penghapusan ditolak, dan dari mana pesan tersebut berasal?
Penghapusan ditolak karena buku `PBO-001` masih direferensikan oleh baris pada tabel `peminjaman` melalui relasi *foreign key*. Saat query `DELETE FROM buku WHERE id = ?` dijalankan, MySQL menolak operasi tersebut dan JDBC melempar `SQLIntegrityConstraintViolationException`. Exception ini ditangkap di `BukuDaoJdbc.hapus(int id)` lalu dibungkus menjadi `DataAksesException` dengan pesan `"Buku tidak dapat dihapus karena sudah memiliki riwayat peminjaman."`, kemudian ditangkap oleh `BukuController.jalankan()` dan ditampilkan ke pengguna lewat `view.tampilkanKesalahan(...)`.

### 3. Klik Stop di Laragon, lalu klik tombol Cari. Pesan apa yang muncul? Jalankan kembali MySQL setelahnya.
Muncul dialog pesan kesalahan dengan isi `"Data buku gagal dibaca."` disertai detail teknis `Communications link failure` (koneksi ke server MySQL ditolak karena layanan sedang berhenti). Aplikasi tidak crash atau berhenti paksa karena `SQLException` dari `Database.buka()` dibungkus menjadi `DataAksesException` di `BukuDaoJdbc.query()` dan ditangani oleh `BukuController.jalankan()`. Setelah MySQL dijalankan kembali di Laragon dan tombol Cari ditekan lagi, data buku kembali tampil normal.

### 4. Di HeidiSQL, jalankan `UPDATE buku SET judul = 'Pro Git Edisi 2' WHERE kode = 'GIT-001'`, lalu klik Cari di aplikasi. Mengapa tabel langsung berubah?
Tabel langsung berubah karena aplikasi tidak menyimpan salinan data secara permanen di memori. Setiap kali tombol **Cari** ditekan, `BukuController.muatData()` memanggil `dao.semua()` atau `dao.cari(kata)` yang membuka koneksi ke MySQL dan menjalankan query `SELECT` terbaru terhadap tabel `buku`, lalu hasilnya langsung dikirim ke `BukuTableModel` untuk memperbarui tampilan `JTable`.

### 5. Ganti kembali `new BukuDaoJdbc()` menjadi `BukuDaoMemori.denganContoh()`. Apakah aplikasi masih berjalan saat MySQL mati?
Ya, aplikasi tetap berjalan normal meskipun MySQL mati. `BukuDaoMemori` menyimpan dan membaca data sepenuhnya dari `List` di memori (RAM) tanpa membuka koneksi JDBC ke MySQL. Hal ini membuktikan manfaat pemisahan melalui interface `BukuDao`: sumber penyimpanan dapat diganti cukup dengan mengubah satu baris di `AplikasiBuku.java` tanpa mengubah `PanelBuku`, `DialogBuku`, `JendelaBuku`, maupun `BukuController`.

---

## Deklarasi Penggunaan AI

- **Alat yang digunakan**: Antigravity (asisten pemrograman AI).
- **Keperluan**: Membantu menyalin dan menyesuaikan konfigurasi proyek Maven (`pom.xml`), menyusun implementasi kelas `Database`, `DataAksesException`, `BukuDaoJdbc`, pembaruan `BukuController` dan `AplikasiBuku` sesuai Modul 12, memverifikasi kompilasi proyek dengan Maven, serta merapikan penulisan jawaban eksperimen Praktikum 6 di `README.md`.
