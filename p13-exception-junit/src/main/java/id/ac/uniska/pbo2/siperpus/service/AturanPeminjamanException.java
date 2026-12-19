package id.ac.uniska.pbo2.siperpus.service;

/**
 * Permintaan yang melanggar aturan perpustakaan, misalnya stok habis.
 * Dibuat checked (turunan Exception) karena pemanggil wajib menangani kondisi ini
 * dan menampilkan pesannya ke pengguna.
 */
public class AturanPeminjamanException extends Exception {

    public AturanPeminjamanException(String pesan) {
        super(pesan);
    }
}
