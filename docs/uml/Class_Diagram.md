# Class Diagram Aset-Pinjam (modul `core`, kondisi kode minggu 6)

Diagram ini mengikuti kode di `core/src/main/java/id/ac/upb/asetpinjam`, bukan rancangan ideal.
Visibility: `+` public, `#` protected, `-` private. Kelas `static` ditandai `$`.
Method yang masih berisi `TODO` (dikerjakan minggu 7, 9, 10) tetap digambar karena signature-nya sudah ada di kode.

```mermaid
classDiagram
direction TB

namespace kontrak {
    class DapatDipinjam {
        <<interface>>
        +bisaDipinjam() boolean
    }
    class AturanDenda {
        <<interface>>
        +hitung(aset Aset, hariTerlambat int) long
    }
}

namespace model {
    class Aset {
        <<abstract>>
        -kode String
        -nama String
        -status StatusAset
        -kondisi Kondisi
        +Aset(kode String, nama String)
        +getKode() String
        +getNama() String
        +getStatus() StatusAset
        +getKondisi() Kondisi
        +setNama(nama String) void
        +setStatus(status StatusAset) void
        +setKondisi(kondisi Kondisi) void
        +bisaDipinjam() boolean
        +getJenis() JenisAset*
        +hitungDenda(hariTerlambat int) long*
        #wajibIsi(nilai String, namaField String)$ String
        #dendaDasar(hariTerlambat int, multiplier int)$ long
    }
    class Ruang {
        -kapasitas int
        +Ruang(kode String, nama String, kapasitas int)
        +getKapasitas() int
        +getJenis() JenisAset
        +hitungDenda(hariTerlambat int) long
    }
    class Laptop {
        -spesifikasi String
        -nomorInventaris String
        +Laptop(kode String, nama String, spesifikasi String, nomorInventaris String)
        +getSpesifikasi() String
        +getNomorInventaris() String
        +getJenis() JenisAset
        +hitungDenda(hariTerlambat int) long
    }
    class AlatLab {
        -laboratorium String
        -tingkatRisiko TingkatRisiko
        +AlatLab(kode String, nama String, laboratorium String, tingkatRisiko TingkatRisiko)
        +getLaboratorium() String
        +getTingkatRisiko() TingkatRisiko
        +getJenis() JenisAset
        +hitungDenda(hariTerlambat int) long
    }
    class Peminjam {
        <<record>>
        +id String
        +nama String
    }
    class Peminjaman {
        -id String
        -peminjam Peminjam
        -aset Aset
        -mulai LocalDateTime
        -selesai LocalDateTime
        -status StatusPeminjaman
        +Peminjaman(id String, peminjam Peminjam, aset Aset, mulai LocalDateTime, selesai LocalDateTime)
        +getId() String
        +getPeminjam() Peminjam
        +getAset() Aset
        +getMulai() LocalDateTime
        +getSelesai() LocalDateTime
        +getStatus() StatusPeminjaman
        +setStatusDariPenyimpanan(status StatusPeminjaman) void
        +ubahStatus(baru StatusPeminjaman) void
    }
    class JenisAset {
        <<enumeration>>
        RUANG
        LAPTOP
        ALAT_LAB
    }
    class StatusAset {
        <<enumeration>>
        TERSEDIA
        DIPINJAM
        RUSAK
    }
    class Kondisi {
        <<enumeration>>
        BAIK
        RUSAK_RINGAN
        RUSAK_BERAT
    }
    class TingkatRisiko {
        <<enumeration>>
        RENDAH
        SEDANG
        TINGGI
    }
    class StatusPeminjaman {
        <<enumeration>>
        DIAJUKAN
        DISETUJUI
        DITOLAK
        DIBATALKAN
        DIPINJAM
        TERLAMBAT
        DIKEMBALIKAN
    }
}

namespace denda {
    class DendaFlat {
        +hitung(aset Aset, hariTerlambat int) long
    }
    class DendaProgresif {
        -BATAS_HARI_BIASA int$
        -PENGALI_LEWAT_BATAS int$
        +hitung(aset Aset, hariTerlambat int) long
    }
    class LayananDenda {
        +LayananDenda(aturan AturanDenda)
        +hitung(aset Aset, hariTerlambat int) long
    }
}

namespace jadwal {
    class JadwalPeminjaman {
        -daftar List~Peminjaman~
        -kuotaLaptop int
        +JadwalPeminjaman(kuotaLaptop int)
        #kuotaLaptop() int
        #daftarMutable() List~Peminjaman~
        +tambah(p Peminjaman) void
        +bentrok(baru Peminjaman) boolean
        +semuaUrutMulai() List~Peminjaman~
        +perAset() Map~String, List~Peminjaman~~
        +hapus(id String) boolean
        +ajukan(baru Peminjaman) void
    }
}

namespace katalog {
    class KatalogAset {
        -daftar List~Aset~
        +tambah(aset Aset) void
        +semua() List~Aset~
        +cari(kata String) List~Aset~
        +cari(kata String, jenis JenisAset) List~Aset~
    }
}

namespace factory {
    class AsetFactory {
        -AsetFactory()
        +buat(jenis JenisAset, kode String, nama String, atribut String...)$ Aset
    }
}

namespace config {
    class Varian {
        -aktif Varian$
        +nim String
        +nama String
        +dendaPerHari int
        +batasDurasiJam int
        +kuotaLaptop int
        +dariNim(nim String, nama String)$ Varian
        +aktif()$ Varian
    }
}

namespace dao {
    class AsetDAO {
        <<interface>>
        +simpan(aset Aset) void
        +cariByKode(kode String) Optional~Aset~
        +semua() List~Aset~
        +perbarui(aset Aset) void
        +hapus(kode String) boolean
    }
    class PeminjamanDAO {
        <<interface>>
        +simpan(peminjaman Peminjaman) void
        +cariById(id String) Optional~Peminjaman~
        +perbaruiStatus(id String, status StatusPeminjaman) boolean
    }
    class JdbcAsetDAO {
        -sumberKoneksi Supplier~Connection~
        +JdbcAsetDAO(sumberKoneksi Supplier~Connection~)
    }
    class JdbcPeminjamanDAO {
        -sumberKoneksi Supplier~Connection~
        -asetDao AsetDAO
        +JdbcPeminjamanDAO(sumberKoneksi Supplier~Connection~, asetDao AsetDAO)
    }
    class Koneksi {
        -Koneksi()
        +baru()$ Connection
    }
}

namespace exception {
    class AsetPinjamException
    class KuotaHabisException
    class PeminjamanBentrokException
    class StatusTidakSahException
    class DataAksesException
}

%% Pewarisan dan realisasi
Aset ..|> DapatDipinjam
Ruang --|> Aset
Laptop --|> Aset
AlatLab --|> Aset
DendaFlat ..|> AturanDenda
DendaProgresif ..|> AturanDenda
JdbcAsetDAO ..|> AsetDAO
JdbcPeminjamanDAO ..|> PeminjamanDAO
KuotaHabisException --|> AsetPinjamException
PeminjamanBentrokException --|> AsetPinjamException
StatusTidakSahException --|> AsetPinjamException
DataAksesException --|> AsetPinjamException

%% Composition: Peminjaman memegang Peminjam dan Aset sebagai field final, tetapi tidak memilikinya
Peminjaman "*" --> "1" Peminjam : peminjam
Peminjaman "*" --> "1" Aset : aset
Peminjaman --> "1" StatusPeminjaman : status

%% Aggregation: kumpulan objek yang hidupnya tidak bergantung pada pengumpul
JadwalPeminjaman o-- "0..*" Peminjaman : daftar
KatalogAset o-- "0..*" Aset : daftar

%% Atribut bertipe enum atau dasar
Aset --> "1" StatusAset : status
Aset --> "1" Kondisi : kondisi
AlatLab --> "1" TingkatRisiko : tingkatRisiko

%% Dependency
Aset ..> Varian : dendaDasar memakai
DendaFlat ..> Aset
DendaProgresif ..> Aset
AturanDenda ..> Aset
LayananDenda --> "1" AturanDenda : aturan
LayananDenda ..> Aset
AsetFactory ..> Aset : membuat
AsetFactory ..> JenisAset
KatalogAset ..> JenisAset
Aset ..> JenisAset : getJenis
JdbcPeminjamanDAO --> "1" AsetDAO : asetDao
JdbcAsetDAO ..> Koneksi
JadwalPeminjaman ..> PeminjamanBentrokException : melempar (minggu 9)
JadwalPeminjaman ..> KuotaHabisException : melempar (minggu 9)
Peminjaman ..> StatusTidakSahException : melempar (minggu 9)
```

## Catatan pembacaan

- **Pewarisan**: `Ruang`, `Laptop`, `AlatLab` mewarisi `Aset` (abstract). `Aset` mengimplementasikan `DapatDipinjam`.
- **Aggregation** (belah ketupat kosong): `JadwalPeminjaman` dan `KatalogAset` hanya menyimpan referensi ke objek yang dibuat di luar
  (lewat `tambah`). Bila jadwal atau katalog dibuang, `Aset` dan `Peminjaman` tetap sah dipakai di tempat lain.
- **Asosiasi** `Peminjaman` ke `Peminjam` dan `Aset`: tiga field itu `final` dan wajib diisi, tetapi `Peminjaman` tidak membuat atau
  menghapus keduanya, jadi bukan composition. Satu `Aset` bisa muncul di banyak `Peminjaman` (multiplicity `*` ke `1`).
- **Composition**: tidak ada di modul `core`. Tidak ada kelas yang membuat dan memiliki bagiannya sendiri sampai hidupnya sama.
  Saya sengaja tidak memaksakan composition supaya diagram tetap jujur terhadap kode.
- `LayananDenda`, `AsetFactory`, dan body method bertanda TODO belum diisi. Signature-nya sudah ada di kode, jadi tetap digambar.
- `JdbcAsetDAO`, `JdbcPeminjamanDAO`, `Koneksi`, `Varian`, `Peminjam`, dan semua enum/exception adalah kelas DISEDIAKAN dosen.