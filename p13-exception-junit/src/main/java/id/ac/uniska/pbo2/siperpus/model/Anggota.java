package id.ac.uniska.pbo2.siperpus.model;

/** Data anggota perpustakaan. Email boleh kosong (null). */
public record Anggota(int id, String npm, String nama, String prodi, String email) {

    /** Salinan anggota dengan id baru setelah disimpan ke penyimpanan data. */
    public Anggota denganId(int idBaru) {
        return new Anggota(idBaru, npm, nama, prodi, email);
    }
}
