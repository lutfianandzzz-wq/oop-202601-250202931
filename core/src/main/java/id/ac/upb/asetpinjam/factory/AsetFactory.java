package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * TODO minggu 10: buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("jenis aset tidak boleh null");
        }
        String[] a = atribut == null ? new  String[0] : atribut;
        return switch (jenis) {
            case  RUANG -> {
                wajibJumlah (jenis,a,1);
                yield new Ruang (kode, nama, angka (a[0], "kapasitas"));
            }
            case  LAPTOP -> {
                wajibJumlah(jenis, a, 2);
                yield new Laptop (kode, nama, a[0], a[1]);
            }
            case ALAT_LAB -> {
                wajibJumlah (jenis, a,2);
                yield new AlatLab(kode,nama , a[0], risiko (a[1]));
            }
        };
    }
    private static void wajibJumlah(JenisAset jenis, String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException(
                    "aset " + jenis + " butuh " + diharapkan + " atribut, diberikan " + atribut.length);
        }
    }

    private static int angka(String teks, String namaAtribut) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(namaAtribut + " harus berupa angka bulat: " + teks, e);
        }
    }

    private static TingkatRisiko risiko(String teks) {
        try {
            return TingkatRisiko.valueOf(teks.trim());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("tingkatRisiko tidak dikenal: " + teks, e);
        }
    }
}

    
