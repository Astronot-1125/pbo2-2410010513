package id.ac.uniska.pbo2.p11;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class PraktikumBukuDanInjeksiTest {

    private static int hitung(String sql, String parameter) throws SQLException {
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Test
    void siklusCrudBukuMengembalikanJumlahBukuSemula() throws SQLException {
        int awal = hitung("SELECT COUNT(*) FROM buku", null);

        int id = CrudBukuKonsol.tambah("PBO-T01", "Uji Java Dasar", "Penguji", 2024, 3);
        assertTrue(id > 0);
        CrudBukuKonsol.ubahStok(id, 5);
        assertEquals(5, hitung("SELECT stok FROM buku WHERE kode = ?", "PBO-T01"));
        CrudBukuKonsol.cariJudul("java");
        CrudBukuKonsol.hapus(id);

        assertEquals(awal, hitung("SELECT COUNT(*) FROM buku", null));
    }

    @Test
    void kodeBukuGandaDitolakConstraintUnique() {
        SQLException e = assertThrows(SQLException.class,
                () -> CrudBukuKonsol.tambah("PBO-001", "Duplikat", "Penguji", 2024, 1));
        assertTrue(e.getMessage().contains("Duplicate entry"));
    }

    @Test
    void injeksiTembusPadaPenggabunganStringTetapiDitolakPreparedStatement() throws SQLException {
        assertTrue(DemoSqlInjection.loginTidakAman("admin' -- ", "tebakan"));
        assertFalse(DemoSqlInjection.loginAman("admin' -- ", "tebakan"));
        assertTrue(DemoSqlInjection.loginAman("admin", "admin123"));
    }
}
