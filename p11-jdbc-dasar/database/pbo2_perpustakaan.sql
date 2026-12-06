-- Basis data contoh PBO 2: SiPerpus (Sistem Informasi Perpustakaan)
-- Dipakai pada Pertemuan 11 sampai 15.
-- Perhatian: skrip ini menghapus dan membuat ulang database pbo2_perpustakaan.

DROP DATABASE IF EXISTS pbo2_perpustakaan;
CREATE DATABASE pbo2_perpustakaan CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pbo2_perpustakaan;

-- Stok adalah jumlah eksemplar yang sedang tersedia di rak
CREATE TABLE buku (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(10) NOT NULL UNIQUE,
    judul VARCHAR(150) NOT NULL,
    penulis VARCHAR(100) NOT NULL,
    tahun SMALLINT NOT NULL,
    stok INT NOT NULL DEFAULT 1,
    CONSTRAINT cek_stok CHECK (stok >= 0)
);

CREATE TABLE anggota (
    id INT AUTO_INCREMENT PRIMARY KEY,
    npm CHAR(10) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    prodi VARCHAR(50) NOT NULL,
    email VARCHAR(100)
);

-- tanggal_kembali bernilai NULL selama buku belum dikembalikan
CREATE TABLE peminjaman (
    id INT AUTO_INCREMENT PRIMARY KEY,
    anggota_id INT NOT NULL,
    buku_id INT NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    jatuh_tempo DATE NOT NULL,
    tanggal_kembali DATE NULL,
    denda INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (anggota_id) REFERENCES anggota (id),
    CONSTRAINT fk_peminjaman_buku FOREIGN KEY (buku_id) REFERENCES buku (id)
);

-- Kata sandi disimpan sebagai hash SHA-256, bukan teks asli
CREATE TABLE pengguna (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    nama VARCHAR(100) NOT NULL
);

INSERT INTO buku (kode, judul, penulis, tahun, stok) VALUES
    ('PBO-001', 'Core Java Fundamentals', 'Cay S. Horstmann', 2024, 2),
    ('PBO-002', 'Java How to Program', 'Paul Deitel', 2017, 1),
    ('RPL-001', 'UML Distilled', 'Martin Fowler', 2003, 2),
    ('RPL-002', 'Clean Code', 'Robert C. Martin', 2008, 1),
    ('HCI-001', 'Don''t Make Me Think', 'Steve Krug', 2014, 1),
    ('BD-001', 'Sistem Basis Data', 'Abdul Kadir', 2019, 3),
    ('JRK-001', 'Jaringan Komputer', 'Andrew S. Tanenbaum', 2021, 2),
    ('GIT-001', 'Pro Git', 'Scott Chacon', 2014, 3);

INSERT INTO anggota (npm, nama, prodi, email) VALUES
    ('2410010001', 'Siti Rahmah', 'Teknik Informatika', 'siti@contoh.com'),
    ('2410010002', 'Budi Santoso', 'Sistem Informasi', 'budi@contoh.com'),
    ('2410010003', 'Nur Aisyah', 'Teknik Informatika', 'aisyah@contoh.com'),
    ('2410010004', 'Ahmad Fauzi', 'Teknik Informatika', NULL),
    ('2410020005', 'Rizky Pratama', 'Sistem Informasi', 'rizky@contoh.com'),
    ('2410020006', 'Dewi Lestari', 'Teknik Informatika', 'dewi@contoh.com');

INSERT INTO peminjaman (anggota_id, buku_id, tanggal_pinjam, jatuh_tempo, tanggal_kembali, denda) VALUES
    (1, 1, '2026-09-01', '2026-09-08', '2026-09-07', 0),
    (2, 3, '2026-09-02', '2026-09-09', '2026-09-12', 3000),
    (3, 1, '2026-09-05', '2026-09-12', NULL, 0),
    (4, 5, '2026-09-11', '2026-09-18', NULL, 0),
    (1, 8, '2026-09-14', '2026-09-21', '2026-09-20', 0),
    (5, 2, '2026-09-15', '2026-09-22', NULL, 0),
    (6, 1, '2026-09-20', '2026-09-27', '2026-09-30', 3000),
    (2, 6, '2026-09-25', '2026-10-02', NULL, 0);

-- Akun contoh: admin / admin123 dan petugas / petugas123
INSERT INTO pengguna (username, password_hash, nama) VALUES
    ('admin', SHA2('admin123', 256), 'Administrator'),
    ('petugas', SHA2('petugas123', 256), 'Petugas Perpustakaan');
