package id.ac.upb.asetpinjam.jadwal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

     /** Status yang menempati jadwal (docs/asumsi.md, A-07). DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak. */
    private static final Set<StatusPeminjaman> MENEMPATI_JADWAL = Set.of(
            StatusPeminjaman.DIAJUKAN,
            StatusPeminjaman.DISETUJUI,
            StatusPeminjaman.DIPINJAM,
            StatusPeminjaman.TERLAMBAT);
    
    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah KEPUTUSAN ANDA (docs/asumsi.md).
     */
   public boolean bentrok(Peminjaman baru) {
    String kodeAset = baru.getAset().getKode();
    for (Peminjaman ada : daftar) {
        if (!MENEMPATI_JADWAL.contains(ada.getStatus())) {
            continue;
        }
        if (!ada.getAset().getKode().equals(kodeAset)) {
            continue;
        }
        if (baru.getMulai().isBefore(ada.getSelesai()) && ada.getMulai().isBefore(baru.getSelesai())) {
            return true;
        }
    }
    return false;
}

    /** TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> salinan = new ArrayList<> (daftar);
        salinan.sort(Comparator.comparing( Peminjaman::getMulai ));
        return salinan;
    }

    /** TODO minggu 7: peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream().collect(Collectors.groupingBy(p -> p.getAset().getKode()));
    
    }

    /** TODO minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf (p -> p.getId().equals(id));
    }

    /**
     * TODO minggu 9: periksa lalu tambahkan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP && laptopAktif (baru.getPeminjam().id()) >= kuotaLaptop) {
            throw new KuotaHabisException (baru.getPeminjam().id(),kuotaLaptop);
        }
        tambah(baru);
    }
    /**Jumlah laptop berstatus DiSetujui atau DiPinjam milik peminjam tertentu. */
    private long laptopAktif(String idPeminjam){
        return daftar.stream()
        .filter(p -> p.getPeminjam().id().equals (idPeminjam))
        .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
        .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI || p.getStatus() == StatusPeminjaman.DIPINJAM)
        .count();
        
    }
}

