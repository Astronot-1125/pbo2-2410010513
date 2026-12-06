package id.ac.uniska.pbo2.p11;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class CrudAnggotaKonsolTest {

    private static final String NPM_UJI = "2410099999";
    private static final String NPM_TANPA_EMAIL = "2410099998";

    private static String ambilEmail(String npm) throws SQLException {
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement("SELECT email FROM anggota WHERE npm = ?")) {
            ps.setString(1, npm);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "TIDAK ADA";
            }
        }
    }

    private static int jumlahAnggota() throws SQLException {
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM anggota");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static String tangkapKeluaran(Aksi aksi) throws SQLException {
        PrintStream asli = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            aksi.jalankan();
        } finally {
            System.setOut(asli);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    interface Aksi {
        void jalankan() throws SQLException;
    }

    @AfterEach
    void bersihkanAnggotaUji() throws SQLException {
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM anggota WHERE npm IN (?, ?)")) {
            ps.setString(1, NPM_UJI);
            ps.setString(2, NPM_TANPA_EMAIL);
            ps.executeUpdate();
        }
    }

    @Test
    void tambahMengembalikanIdBaruDanMenyimpanEmail() throws SQLException {
        int id = CrudAnggotaKonsol.tambah(NPM_UJI, "Anggota Uji", "Teknik Informatika", "uji@contoh.com");
        assertTrue(id > 0);
        assertEquals("uji@contoh.com", ambilEmail(NPM_UJI));
    }

    @Test
    void tambahTanpaEmailMenyimpanNull() throws SQLException {
        CrudAnggotaKonsol.tambah(NPM_TANPA_EMAIL, "Tanpa Email", "Sistem Informasi", null);
        assertNull(ambilEmail(NPM_TANPA_EMAIL));
    }

    @Test
    void tampilkanSemuaUrutNpmDenganNamaDanProdi() throws SQLException {
        String keluaran = tangkapKeluaran(CrudAnggotaKonsol::tampilkanSemua);
        assertTrue(keluaran.contains("2410010001"));
        assertTrue(keluaran.contains("Siti Rahmah"));
        assertTrue(keluaran.indexOf("2410010001") < keluaran.indexOf("2410020006"));
    }

    @Test
    void cariNamaHanyaMenampilkanYangCocok() throws SQLException {
        String keluaran = tangkapKeluaran(() -> CrudAnggotaKonsol.cariNama("ahm"));
        assertTrue(keluaran.contains("Siti Rahmah"));
        assertTrue(keluaran.contains("Ahmad Fauzi"));
        assertTrue(keluaran.contains("tanpa email"));
        assertTrue(!keluaran.contains("Budi Santoso"));
    }

    @Test
    void ubahEmailMencetakSatuBarisTerpengaruh() throws SQLException {
        CrudAnggotaKonsol.tambah(NPM_UJI, "Anggota Uji", "Teknik Informatika", "lama@contoh.com");
        String keluaran = tangkapKeluaran(() -> CrudAnggotaKonsol.ubahEmail(NPM_UJI, "baru@contoh.com"));
        assertTrue(keluaran.contains("baris terpengaruh: 1"));
        assertEquals("baru@contoh.com", ambilEmail(NPM_UJI));
    }

    @Test
    void hapusNpmMenghapusAnggota() throws SQLException {
        CrudAnggotaKonsol.tambah(NPM_UJI, "Anggota Uji", "Teknik Informatika", null);
        CrudAnggotaKonsol.hapusNpm(NPM_UJI);
        assertEquals("TIDAK ADA", ambilEmail(NPM_UJI));
    }

    @Test
    void npmGandaDitolak() {
        assertThrows(SQLException.class,
                () -> CrudAnggotaKonsol.tambah("2410010001", "Ganda", "Teknik Informatika", null));
    }

    @Test
    void hapusAnggotaYangPunyaPeminjamanDitolakForeignKey() {
        SQLException e = assertThrows(SQLException.class, () -> CrudAnggotaKonsol.hapusNpm("2410010001"));
        assertTrue(e.getMessage().contains("fk_peminjaman_anggota"));
    }

    @Test
    void mainBerjalanTuntasDanJumlahAnggotaKembaliSemula() throws SQLException {
        int awal = jumlahAnggota();
        String keluaran = tangkapKeluaran(() -> CrudAnggotaKonsol.main(new String[0]));
        assertTrue(keluaran.contains(NPM_UJI));
        assertTrue(keluaran.contains("fk_peminjaman_anggota"));
        assertEquals(awal, jumlahAnggota());
    }
}
