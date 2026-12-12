package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.jam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tes milik saya untuk keputusan di docs/asumsi.md:
 * A-01 (rentang setengah terbuka), A-03 (aset sama dua kali pada hari yang sama), A-07 (status yang menempati jadwal).
 */
class BatasBentrokTest {

    private JadwalPeminjaman jadwal;

    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }

    // A-01

    @Test
    void selesaiSamaDenganMulai() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void mulaiSamaDenganSelesaiPeminjamanSesudahnya() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 11, 13));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void tumpangTindihSatuMenitBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = new Peminjaman("2", peminjam("P2"), ruang("R-1"),
                LocalDateTime.of(2026, 3, 2, 10, 59), jam(13));
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    @Test
    void rentangPersisSamaBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    // A-03

    @Test
    void peminjamSamaAsetSamaTerpisahWaktuBoleh() {
        var p = peminjam("P1");
        jadwal.tambah(pinjam("1", p, ruang("R-1"), 8, 10));
        Peminjaman sore = pinjam("2", p, ruang("R-1"), 14, 16);
        assertThat(jadwal.bentrok(sore)).isFalse();
    }

    // A-07

    @Test
    void diajukanMenempatiJadwal() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    @Test
    void disetujuiDipinjamDanTerlambatMenempatiJadwal() {
        int nomor = 0;
        for (StatusPeminjaman status : new StatusPeminjaman[] {
                StatusPeminjaman.DISETUJUI, StatusPeminjaman.DIPINJAM, StatusPeminjaman.TERLAMBAT}) {
            JadwalPeminjaman j = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
            Peminjaman ada = pinjam("ada" + nomor, peminjam("P1"), ruang("R-1"), 9, 11);
            ada.setStatusDariPenyimpanan(status);
            j.tambah(ada);
            Peminjaman baru = pinjam("baru" + nomor, peminjam("P2"), ruang("R-1"), 10, 12);
            assertThat(j.bentrok(baru)).as("status " + status).isTrue();
            nomor++;
        }
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        Peminjaman ditolak = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        ditolak.setStatusDariPenyimpanan(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        Peminjaman batal = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        batal.setStatusDariPenyimpanan(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(batal);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void dikembalikanTidakMenempatiJadwal() {
        Peminjaman selesai = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        selesai.setStatusDariPenyimpanan(StatusPeminjaman.DIKEMBALIKAN);
        jadwal.tambah(selesai);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    // Perilaku koleksi

    @Test
    void semuaUrutMulaiMengembalikanSalinan() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 8, 9));
        jadwal.semuaUrutMulai().clear();
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void hapusIdTidakAdaMengembalikanFalse() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 8, 9));
        assertThat(jadwal.hapus("tidak-ada")).isFalse();
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void perAsetKosongBilaJadwalKosong() {
        assertThat(jadwal.perAset()).isEmpty();
    }
}