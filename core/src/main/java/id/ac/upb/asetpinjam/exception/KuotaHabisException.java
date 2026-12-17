package id.ac.upb.asetpinjam.exception;

/** Minggu 9: kuota peminjaman peminjam sudah habis. Pesan harus menyebut peminjam dan kuotanya. */
public class KuotaHabisException extends AsetPinjamException {

    public KuotaHabisException(String idPeminjam, int kuota) {
        super("Peminjam" + idPeminjam + " sudah mencapai kuota laptop (" + kuota +")");
    }
}
