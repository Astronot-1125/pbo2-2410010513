# P13: Exception Handling dan Unit Test

- **Nama:** Muhammad Azka Arota Faslah
- **NPM:** 2410010513
- **Kelas:** 5C Regular Pagi
- **Mata Kuliah:** Pemrograman Berbasis Objek 2 (PBO 2)

## Ringkasan Proyek

Proyek Maven `p13-exception-junit` mengimplementasikan aturan bisnis peminjaman buku, custom checked exception (`AturanPeminjamanException`), pencatatan log dengan `java.util.logging`, validasi input (`Validator`), serta unit test JUnit 5 memakai DAO di memori tanpa database.

Fitur latihan mandiri `perpanjang(int peminjamanId, LocalDate tanggal)` di `PeminjamanService` menambah 7 hari pada jatuh tempo dengan aturan:
- Data peminjaman harus ditemukan.
- Peminjaman yang sudah dikembalikan tidak dapat diperpanjang.
- Peminjaman yang sudah melewati jatuh tempo (terlambat) tidak dapat diperpanjang.
- Peminjaman hanya dapat diperpanjang satu kali (dideteksi dari selisih `tanggalPinjam` dan `jatuhTempo` yang sudah melebihi 7 hari).

## Hasil Pengujian (Test Results)

Seluruh **33 unit test lulus** (`Failures: 0, Errors: 0, Skipped: 0`) tanpa mengubah file `PerpanjanganTest.java`:
- `ValidatorTest`: 17 test lulus
- `PeminjamanServiceTest`: 12 test lulus
- `PerpanjanganTest`: 4 test lulus

> **[SCREENSHOT]** Jalankan **Test** pada proyek `p13-exception-junit` di Apache NetBeans, lalu simpan tangkapan layar panel **Test Results** (menunjukkan 33 test lulus) sebagai `docs/test-results.png` dan tampilkan di sini:
>
> `![Test Results 33 Test Lulus](docs/test-results.png)`

## Catatan Hasil Eksperimen Praktikum 6

Setiap eksperimen dilakukan satu per satu pada `PeminjamanService` dan `PeminjamanServiceTest`, lalu kode dikembalikan ke kondisi semula.

### 1. Mengubah `DENDA_PER_HARI` menjadi `2000`
- **Hasil:** 3 test gagal (`Failures: 3, Errors: 0`).
- **Test yang gagal dan pesan:**
  - `hitungDendaSesuaiHariTerlambat` (kasus 1 hari): `expected: <1000> but was: <2000>`
  - `hitungDendaSesuaiHariTerlambat` (kasus 5 hari): `expected: <5000> but was: <10000>`
  - `kembaliTerlambatDikenaiDenda` (terlambat 3 hari): `expected: <3000> but was: <6000>`
- **Penyebab:** Tarif denda per hari berubah menjadi dua kali lipat dari aturan bisnis (Rp1.000/hari), sehingga semua skenario keterlambatan menghasilkan denda 2x lebih besar dari ekspektasi test.

### 2. Menghapus `Math.max(0, ...)` pada `hitungDenda`
- **Hasil:** 1 test gagal (`Failures: 1, Errors: 0`).
- **Test yang gagal dan pesan:**
  - `hitungDendaSesuaiHariTerlambat` (kasus `-2` hari sebelum jatuh tempo): `expected: <0> but was: <-2000>`
- **Penyebab:** Ketika buku dikembalikan lebih cepat 2 hari sebelum jatuh tempo, `ChronoUnit.DAYS.between` menghasilkan nilai negatif (`-2`). Tanpa `Math.max(0, hariTerlambat)`, denda bernilai negatif (`-2000`) alih-alih `0`.

### 3. Mengomentari pemeriksaan `peminjaman.sudahKembali()` pada `kembalikan`
- **Hasil:** 1 test gagal (`Failures: 1, Errors: 0`).
- **Test yang gagal dan pesan:**
  - `kembalikanDuaKaliDitolak`: `Expected id.ac.uniska.pbo2.siperpus.service.AturanPeminjamanException to be thrown, but nothing was thrown.`
- **Penyebab:** Tanpa pemeriksaan `sudahKembali()`, peminjaman yang sudah selesai tetap diproses ulang tanpa melempar `AturanPeminjamanException`, sehingga buku bisa dikembalikan berkali-kali dan stok ikut bertambah lagi.

### 4. Menghapus anotasi `@BeforeEach` pada `PeminjamanServiceTest`
- **Hasil:** 8 test bermasalah (`Failures: 1, Errors: 7`), hanya 4 kasus parameterized `hitungDendaSesuaiHariTerlambat` yang lulus karena memanggil method `static`.
- **Test yang gagal/error dan pesan:**
  - `pinjamDitolakJikaAnggotaTidakAda` (Failure): `Unexpected exception type thrown, expected: <AturanPeminjamanException> but was: <java.lang.NullPointerException>` (`this.buku` is null).
  - 7 test lainnya (`pinjamMengurangiStokDanMenetapkanJatuhTempo`, `pinjamDitolakJikaStokHabis`, `pinjamDitolakJikaMencapaiBatas`, `kembaliTepatWaktu`, `kembaliTerlambatDikenaiDenda`, `kembalikanDuaKaliDitolak`, `tanggalKembaliSebelumPinjamDitolak`) mengalami `NullPointerException` karena `this.bukuDao`, `this.buku`, atau `this.anggota` bernilai `null`.
- **Penyebab:** Tanpa `@BeforeEach`, method `siapkanData()` tidak dijalankan sebelum setiap test, sehingga objek DAO, service, buku, dan anggota tidak pernah diinisialisasi.

## Deklarasi Penggunaan AI

Dalam pengerjaan tugas ini saya menggunakan **Antigravity (Gemini)** untuk membantu menyusun struktur proyek Maven `p13-exception-junit` sesuai Modul 13, mengimplementasikan method `perpanjang` pada `PeminjamanService`, menambahkan komentar kode yang ringkas dan relevan untuk NetBeans, serta menjalankan dan mendokumentasikan hasil 4 eksperimen Praktikum 6. Seluruh hasil kompilasi dan 33 unit test telah diverifikasi lulus melalui Maven.
