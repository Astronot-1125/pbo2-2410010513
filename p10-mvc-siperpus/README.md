# Tugas 10 - Class Diagram dan MVC (SiPerpus)

**Mata Kuliah:** Pemrograman Berbasis Objek 2 (PBO 2)  
**Program Studi:** S1 Teknik Informatika  
**Fakultas:** Fakultas Teknologi Informasi, Universitas Islam Kalimantan (UNISKA) Muhammad Arsyad Al Banjari  

---

## Identitas Mahasiswa

- **Nama:** Muhammad Azka Arota Faslah
- **NPM:** 2410010513
- **Kelas:** 5C Regular Pagi Banjarmasin
- **Mata Kuliah:** PBO 2 (Pemrograman Berbasis Objek 2)
- **Repository GitHub:** `pbo2-2410010513`
- **Direktori Proyek:** `p10-mvc-siperpus`

---

## Deskripsi Proyek

Proyek `p10-mvc-siperpus` merupakan implementasi arsitektur **Model-View-Controller (MVC)** dan pola perancangan **Data Access Object (DAO)** menggunakan bahasa pemrograman Java dan pustaka GUI Swing dengan tema modern **FlatLaf**.

### Struktur Paket dan Kelas
```text
id.ac.uniska.pbo2.siperpus/
│
├── model/
│   └── Buku.java                  # Record representasi entitas domain Buku (immutable)
│
├── dao/
│   ├── BukuDao.java              # Interface kontrak abstraksi akses data buku
│   └── memori/
│       └── BukuDaoMemori.java     # Implementasi penyimpanan data di memori (in-memory)
│
├── view/
│   ├── BukuTableModel.java       # Tabel model turunan AbstractTableModel
│   ├── PanelBuku.java + .form    # JPanel Form daftar buku, filter, dan tombol aksi
│   ├── DialogBuku.java + .form   # JDialog Form input/edit buku dengan validasi
│   └── JendelaBuku.java + .form  # JFrame Form utama sebagai penampung PanelBuku
│
├── controller/
│   └── BukuController.java       # Penghubung antara View dan Model/DAO
│
└── AplikasiBuku.java             # Entry point / perakit aplikasi (main class)
```

> **Catatan Aturan Modul:** Sesuai ketentuan tugas, seluruh tampilan GUI (`PanelBuku`, `DialogBuku`, dan `JendelaBuku`) dilengkapi dengan file form NetBeans GUI Builder (`.form`).

---

## Jawaban Eksperimen Praktikum 6

Berikut adalah hasil pengamatan dan analisis dari kelima eksperimen pada Praktikum 6 (Modul 10):

### Eksperimen 1
**Soal:**  
*Di `AplikasiBuku`, ganti `BukuDaoMemori.denganContoh()` menjadi `new BukuDaoMemori()`. Apa yang tampil saat aplikasi dibuka, dan kelas mana saja yang perlu diubah?*

**Jawaban:**  
- **Apa yang tampil saat aplikasi dibuka:**  
  Tabel data buku akan tampil dalam keadaan **kosong (0 baris data)**, dan label status di bagian bawah jendela menampilkan pesan `"Menampilkan 0 buku"`. Tombol **Ubah** dan **Hapus** berada dalam kondisi nonaktif (*disabled*) karena tidak ada baris yang dipilih.
- **Kelas yang perlu diubah:**  
  Hanya **satu kelas**, yaitu `AplikasiBuku.java` pada baris inisialisasi:  
  `BukuDao dao = new BukuDaoMemori();`.  
  Kelas lainnya (`BukuController`, `PanelBuku`, `DialogBuku`, `BukuDao`, dll.) sama sekali **tidak perlu diubah**. Hal ini mendemonstrasikan fleksibilitas dan *loose coupling* dari pola MVC dan DAO: Controller hanya bergantung pada abstraksi interface `BukuDao`, bukan pada cara data diinisialisasi.

---

### Eksperimen 2
**Soal:**  
*Tambahkan buku berkode PBO-001. Perhatikan isi dialog yang muncul kembali setelah pesan kesalahan.*

**Jawaban:**  
- **Pengamatan:**  
  Ketika pengguna mencoba menyimpan buku baru dengan kode `PBO-001` (yang sudah terdaftar di data contoh), sistem memunculkan dialog peringatan/kesalahan: `"Kode PBO-001 sudah dipakai buku lain."`.
- **Isi dialog setelah pesan ditutup:**  
  Setelah menekan tombol OK pada pesan kesalahan, dialog form penambahan buku otomatis terbuka kembali dengan **seluruh isian sebelumnya (kode, judul, penulis, tahun terbit, dan jumlah stok) tetap utuh dan tidak hilang**.
- **Analisis Alur:**  
  Hal ini terjadi karena pada `BukuController.java`, pemanggilan dialog form dilakukan di dalam perulangan `while (true)`:
  ```java
  isian = view.tampilkanDialog("Tambah Buku", isian);
  ```
  Objek `isian` dikirimkan kembali sebagai parameter `awal` pada dialog, sehingga pengguna tidak perlu mengetik ulang seluruh data dari nol melainkan cukup mengoreksi bagian yang salah (kode buku). Ini memberikan pengalaman pengguna (*user experience*) yang sangat baik.

---

### Eksperimen 3
**Soal:**  
*Coba pindahkan pemanggilan `dao.hapus` ke dalam `PanelBuku`. Kelas apa yang sekarang harus diimpor oleh `PanelBuku`, dan mengapa hal ini melanggar pola MVC?*

**Jawaban:**  
- **Kelas yang harus diimpor:**  
  `PanelBuku` harus mengimpor `id.ac.uniska.pbo2.siperpus.dao.BukuDao` (atau implementasinya) dan harus memiliki atribut instansi DAO tersebut.
- **Mengapa melanggar pola MVC:**  
  Dalam arsitektur MVC:
  1. **View** (`PanelBuku`) hanya bertanggung jawab atas **penyusunan antarmuka grafis (UI)** dan menampilkan data kepada pengguna. View tidak boleh mengetahui bagaimana data disimpan, dikelola, atau dihapus (*persistence logic*).
  2. Jika View memanggil DAO secara langsung, terjadi hubungan keterikatan erat (*tight coupling*) antara antarmuka dan lapisan data, melanggar prinsip *Separation of Concerns*.
  3. Logika bisnis dan penanganan aksi pengguna (misalnya konfirmasi penghapusan, pemanggilan DAO, pembaruan tabel, dan penanganan notifikasi) adalah tanggung jawab **Controller**.  
  Aturan praktis MVC menegaskan: *"View tidak memanggil DAO secara langsung, dan DAO tidak mengenal komponen Swing."*

---

### Eksperimen 4
**Soal:**  
*Tambahkan method `List<Buku> stokHabis();` pada interface `BukuDao`. Kelas mana yang langsung gagal dikompilasi, dan mengapa?*

**Jawaban:**  
- **Kelas yang gagal dikompilasi:**  
  Kelas **`id.ac.uniska.pbo2.siperpus.dao.memori.BukuDaoMemori`**.
- **Penyebab:**  
  Dalam Java, `BukuDaoMemori` adalah kelas konkret (*non-abstract class*) yang mengimplementasikan kontrak interface `BukuDao` (`implements BukuDao`). Ketika sebuah method abstrak baru ditambahkan pada interface, semua kelas konkret yang mengimplementasikannya **wajib meng-override dan mengimplementasikan method tersebut**. Kompilator Java (`javac`) akan menolak kompilasi dengan galat:  
  `BukuDaoMemori is not abstract and does not override abstract method stokHabis() in BukuDao`.

---

### Eksperimen 5
**Soal:**  
*Di tab Design `PanelBuku`, tambahkan tombol Cetak ke `tombolPanel` tanpa membuat event. Kelas mana yang perlu diubah agar tombol itu melakukan sesuatu, dan mengapa bukan `PanelBuku`?*

**Jawaban:**  
- **Kelas yang perlu diubah:**  
  Kelas **`BukuController.java`** (setelah menambahkan method *getter* `public JButton getCetakButton()` pada `PanelBuku.java`).
- **Mengapa bukan `PanelBuku`:**  
  Sesuai arsitektur MVC, View (`PanelBuku`) tidak boleh memuat logika keputusan atau aksi bisnis. View hanya menyediakan antarmuka visual dan mengekspos komponen melalui *getter*. Pemasangan event listener (`addActionListener`) dilakukan oleh **Controller** agar Controller dapat mengorkestrasi alur kerja (misalnya mengambil data cetak dari DAO, memanggil modul pencetakan/PDF, atau menampilkan dialog konfirmasi). Dengan demikian, tampilan tetap pasif (*thin view*) dan mudah dipelihara (*maintainable*).

---

## Deklarasi Penggunaan AI

Sesuai dengan ketentuan penugasan mata kuliah Pemrograman Berbasis Objek 2:

- **Alat Bantu AI yang Digunakan:** Antigravity AI Assistant (Google DeepMind Gemini).
- **Keperluan Penggunaan:**
  1. Membantu menelaah dan menyusun struktur modul Praktikum 10 sesuai standar arsitektur MVC dan DAO.
  2. Membantu verifikasi penulisan kode sumber (`.java`) dan format XML NetBeans GUI Builder (`.form`).
  3. Membantu perumusan penjelasan konseptual dan analisis teoritis pada jawaban eksperimen Praktikum 6.
  4. Pengujian build dan kompilasi proyek Maven secara otomatis melalui terminal.
- **Pernyataan:** Seluruh logika kode, struktur proyek, dan alur aplikasi telah dipelajari, dipahami, dan disesuaikan dengan ketentuan silabus serta instruksi dosen pengampu PBO 2.
