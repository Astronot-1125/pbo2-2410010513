# Tugas 11 - Akses Database dengan JDBC

- Nama: Muhammad Azka Arota Faslah
- NPM: 2410010513
- Kelas: 5C Regular Pagi
- Mata Kuliah: Pemrograman Berbasis Objek 2 (PBO 2)
- Repository: `pbo2-2410010513`
- Direktori Proyek: `p11-jdbc-dasar`

## Ringkasan Proyek

Proyek Maven `p11-jdbc-dasar` (package `id.ac.uniska.pbo2.p11`) menghubungkan aplikasi Java dengan database MySQL `pbo2_perpustakaan` menggunakan driver `com.mysql:mysql-connector-j:8.4.0`. Konfigurasi koneksi dibaca dari `config.properties` yang diabaikan oleh `.gitignore`, sedangkan `config.example.properties` disimpan di repository sebagai contoh konfigurasi. Seluruh operasi JDBC menggunakan `PreparedStatement` dan `try-with-resources` (kecuali method demonstrasi `loginTidakAman` pada `DemoSqlInjection`).

Struktur file utama:

```text
p11-jdbc-dasar/
├── .gitignore
├── config.example.properties
├── pom.xml
├── README.md
├── database/
│   └── pbo2_perpustakaan.sql
├── docs/
│   └── screenshot-crud-anggota.png
└── src/
    ├── main/java/id/ac/uniska/pbo2/p11/
    │   ├── KoneksiDatabase.java
    │   ├── UjiKoneksi.java
    │   ├── CrudBukuKonsol.java
    │   ├── DemoSqlInjection.java
    │   └── CrudAnggotaKonsol.java
    └── test/java/id/ac/uniska/pbo2/p11/
        ├── KoneksiDatabaseTest.java
        ├── PraktikumBukuDanInjeksiTest.java
        └── CrudAnggotaKonsolTest.java
```

### Cara Menjalankan

1. Jalankan MySQL di Laragon, lalu impor `database/pbo2_perpustakaan.sql`.
2. Salin `config.example.properties` menjadi `config.properties` dan sesuaikan `db.url`, `db.user`, serta `db.password` lokal.
3. Jalankan kompilasi dan pengujian dengan `mvn test`, atau jalankan kelas konsol tertentu, misalnya:
   ```bash
   mvn exec:java -Dexec.mainClass=id.ac.uniska.pbo2.p11.CrudAnggotaKonsol
   ```

## Tangkapan Layar Keluaran `CrudAnggotaKonsol`

![Keluaran CrudAnggotaKonsol](docs/screenshot-crud-anggota.png)

### Mengapa MySQL Menolak Penghapusan Anggota `2410010001`?

Saat `hapusNpm("2410010001")` dijalankan, MySQL melempar `SQLIntegrityConstraintViolationException`:

```text
Cannot delete or update a parent row: a foreign key constraint fails
(`pbo2_perpustakaan`.`peminjaman`, CONSTRAINT `fk_peminjaman_anggota`
FOREIGN KEY (`anggota_id`) REFERENCES `anggota` (`id`))
```

Anggota dengan NPM `2410010001` (Siti Rahmah, `id = 1`) masih dirujuk oleh dua baris riwayat pada tabel `peminjaman` (`anggota_id = 1`). Tabel `peminjaman` memiliki constraint `fk_peminjaman_anggota` tanpa `ON DELETE CASCADE`, sehingga MySQL menolak penghapusan baris induk di tabel `anggota` agar integritas referensial tetap terjaga dan tidak muncul data peminjaman tanpa pemilik.

## Jawaban Eksperimen Praktikum 6

Keempat eksperimen dijalankan langsung terhadap MySQL 8.0.30 di Laragon dan proyek `p11-jdbc-dasar`, lalu seluruh konfigurasi dan kode dikembalikan ke kondisi semula.

### 1. MySQL dihentikan di Laragon, lalu `UjiKoneksi` dijalankan

Pesan yang muncul di konsol:

```text
Koneksi gagal: Communications link failure

The last packet sent successfully to the server was 0 milliseconds ago. The driver has not received any packets from the server.
```

Penjelasan: `DriverManager.getConnection(...)` melempar `SQLException` (`CommunicationsException`) karena server MySQL pada `localhost:3306` tidak menerima koneksi. Blok `catch (SQLException e)` di `UjiKoneksi.main` menangkap exception tersebut dan mencetak pesan `Koneksi gagal: ...`.

### 2. Nama `config.properties` diganti menjadi `config.txt`, lalu `UjiKoneksi` dijalankan

Exception yang terjadi:

```text
Exception in thread "main" java.lang.IllegalStateException: File config.properties tidak ditemukan. Salin config.example.properties menjadi config.properties.
    at id.ac.uniska.pbo2.p11.KoneksiDatabase.bacaKonfigurasi(KoneksiDatabase.java:38)
    at id.ac.uniska.pbo2.p11.KoneksiDatabase.buka(KoneksiDatabase.java:29)
    at id.ac.uniska.pbo2.p11.KoneksiDatabase.buka(KoneksiDatabase.java:25)
    at id.ac.uniska.pbo2.p11.UjiKoneksi.main(UjiKoneksi.java:11)
```

Penjelasan: Exception yang dilempar adalah `java.lang.IllegalStateException` (unchecked exception) dari method `KoneksiDatabase.bacaKonfigurasi`, yang dipanggil melalui `KoneksiDatabase.buka`. Karena `UjiKoneksi.main` hanya menangkap `SQLException`, `IllegalStateException` tidak tertangkap dan menghentikan program dengan stack trace.

### 3. Kode `PBO-101` di `CrudBukuKonsol` diubah menjadi `PBO-001`

Pesan kesalahan yang muncul:

```text
Exception in thread "main" java.sql.SQLIntegrityConstraintViolationException: Duplicate entry 'PBO-001' for key 'buku.kode'
```

Penjelasan: Perintah `INSERT` ditolak karena kode `PBO-001` sudah ada di tabel `buku` (judul *Core Java Fundamentals*). Constraint yang bekerja adalah `UNIQUE` pada kolom `kode` (`kode VARCHAR(10) NOT NULL UNIQUE`), yang melarang dua baris buku memiliki kode yang sama.

### 4. Baris `ps.setString(1, "%" + kata + "%")` dihapus dari `cariJudul`

Keluaran dan exception yang terjadi:

```text
Buku baru disimpan dengan id 13
Stok diubah, baris terpengaruh: 1
Exception in thread "main" java.sql.SQLException: No value specified for parameter 1
    at com.mysql.cj.jdbc.ClientPreparedStatement.executeQuery(ClientPreparedStatement.java:1025)
    at id.ac.uniska.pbo2.p11.CrudBukuKonsol.cariJudul(CrudBukuKonsol.java:69)
    at id.ac.uniska.pbo2.p11.CrudBukuKonsol.main(CrudBukuKonsol.java:22)
```

Penjelasan: Query `SELECT kode, judul FROM buku WHERE judul LIKE ? ORDER BY judul` memiliki satu placeholder `?` yang wajib diisi nilainya sebelum `executeQuery()` dipanggil. Karena parameter ke-1 tidak diisi, MySQL Connector/J melempar `SQLException: No value specified for parameter 1`. Dampaknya, eksekusi berhenti sebelum `hapus(id)` dijalankan sehingga buku uji `PBO-101` tertinggal di tabel `buku` dan perlu dibersihkan atau di-reset dengan skrip SQL sebelum program dijalankan ulang.

## Deklarasi Penggunaan AI

- Alat yang dipakai: Antigravity AI Assistant.
- Keperluan penggunaan:
  1. Menyiapkan struktur proyek Maven `p11-jdbc-dasar`, `pom.xml`, dan pengujian otomatis JUnit 5 untuk memverifikasi koneksi, CRUD, SQL injection, dan constraint foreign key.
  2. Membantu implementasi kelas latihan mandiri `CrudAnggotaKonsol` beserta verifikasi eksekusi keempat eksperimen Praktikum 6 di MySQL lokal.
  3. Membantu penyusunan `README.md` dan pembuatan tangkapan layar keluaran konsol `CrudAnggotaKonsol`.
- Seluruh kode, skrip SQL, dan hasil eksperimen telah dijalankan dan diverifikasi di lingkungan lokal tanpa memasukkan kata sandi atau kredensial ke repository maupun layanan AI.
