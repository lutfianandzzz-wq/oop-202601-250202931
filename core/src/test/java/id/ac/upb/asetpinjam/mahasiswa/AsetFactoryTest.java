package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Tes milik saya untuk AsetFactory (minggu 10). */
class AsetFactoryTest {

    @Test
    void kapasitasNolDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void kapasitasNegatifDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void atributKelebihanDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10", "lebih"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void atributNullDiperlakukanSebagaiKosong() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", (String[]) null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void kodeKosongTetapDitolakOlehAset() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, " ", "Aula", "10"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ruangDariFactoryMemilikiKodeDanKapasitas() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-7", "Lab Komputer", "35");
        assertThat(a).isInstanceOf(Ruang.class);
        assertThat(a.getKode()).isEqualTo("R-7");
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(35);
    }

    @Test
    void tingkatRisikoHurufKecilDitolakKarenaNamaEnumHarusPersis() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Kimia", "tinggi"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void alatLabMemilikiRisikoSesuaiMasukan() {
        AlatLab a = (AlatLab) AsetFactory.buat(JenisAset.ALAT_LAB, "T-2", "Mikroskop", "Lab Biologi", "SEDANG");
        assertThat(a.getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
        assertThat(a.getLaboratorium()).isEqualTo("Lab Biologi");
    }
}