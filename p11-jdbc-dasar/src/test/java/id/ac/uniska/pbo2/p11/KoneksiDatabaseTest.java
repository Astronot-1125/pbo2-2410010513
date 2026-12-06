package id.ac.uniska.pbo2.p11;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class KoneksiDatabaseTest {

    @Test
    void bukaTerhubungKeDatabasePbo2Perpustakaan() throws SQLException {
        try (Connection conn = KoneksiDatabase.buka()) {
            assertFalse(conn.isClosed());
            assertEquals("pbo2_perpustakaan", conn.getCatalog());
        }
    }

    @Test
    void fileKonfigurasiHilangMemberiPesanUntukMenyalinContoh() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> KoneksiDatabase.buka(Path.of("tidak-ada.properties")));
        assertTrue(e.getMessage().contains("config.example.properties"));
    }
}
