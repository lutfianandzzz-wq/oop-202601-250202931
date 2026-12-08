# Prinsip SOLID di Aset-Pinjam

Saya menunjukkan dua prinsip: **OCP** (Open/Closed) dan **DIP** (Dependency Inversion).
Kedua contoh ada di kode yang sudah saya kerjakan, bukan rencana.

## 1. Open/Closed Principle (OCP): `Aset`, `AturanDenda`, dan subclass-nya

Kelas terbuka untuk ditambah, tertutup untuk diubah. Ada dua tempat yang memperlihatkannya:

- **Hierarki `Aset`.** `Aset` mendeklarasikan `hitungDenda(int)` dan `getJenis()` sebagai method abstrak. `Ruang`, `Laptop`, dan `AlatLab`
  masing-masing meng-override dengan pengali sendiri (1x, 2x, 4x) lewat `dendaDasar(...)`. Bila besok ada jenis baru, misalnya `Proyektor`,
  saya cukup membuat kelas baru yang `extends Aset`. Kode di `Aset`, `KatalogAset`, dan `DendaFlat` tidak perlu diubah, karena mereka
  hanya memanggil `aset.hitungDenda(...)` dan Java memilih versi yang benar saat program berjalan.
- **Interface `AturanDenda`.** `DendaFlat` dan `DendaProgresif` adalah dua cara menghitung denda yang bisa dipertukarkan. Aturan ketiga
  (misalnya denda dengan batas maksimum) cukup menjadi kelas baru yang mengimplementasikan `AturanDenda`, tanpa membongkar kelas aset
  atau dua aturan yang sudah ada.

Alasan prinsip ini memudahkan pengembangan: perubahan kebutuhan ditangani dengan menambah kelas, sehingga kode lama yang sudah
lulus tes tidak ikut berisiko rusak.

## 2. Dependency Inversion Principle (DIP): `JdbcPeminjamanDAO` dan `DendaProgresif`

Modul tingkat atas bergantung pada abstraksi, bukan pada kelas konkret:

- `JdbcPeminjamanDAO` menerima `AsetDAO` (interface) di konstruktornya, bukan `JdbcAsetDAO`. Ia juga menerima
  `Supplier<Connection>` sehingga tidak memanggil `Koneksi.baru()` secara langsung. Dalam tes, kedua ketergantungan itu bisa diganti
  objek tiruan tanpa database sungguhan. Itulah yang dimaksud DIP meningkatkan testability.
- `DendaFlat` dan `DendaProgresif` hanya mengenal tipe abstrak `Aset`, tidak mengenal `Ruang`, `Laptop`, atau `AlatLab`.
  Di `DendaProgresif`, tarif biasa diambil dari `aset.hitungDenda(...)`, sehingga pengali tiap jenis ikut terpakai tanpa salinan angka.

`LayananDenda` (Strategy, minggu 10) akan menyuntikkan `AturanDenda` lewat konstruktor. Itu penerapan DIP berikutnya, tetapi saat ini
masih `TODO`, jadi tidak saya hitung sebagai bukti minggu 6.

## Catatan kejujuran

Tidak semua kode saya sudah ideal. Contohnya `Aset.dendaDasar` memanggil `Varian.aktif()` yang bersifat statis dan global, sehingga
`Aset` bergantung langsung pada kelas konkret `Varian`. Ini pelanggaran DIP kecil. Saya membiarkannya karena `Varian` disediakan dosen
dan tidak boleh diubah, dan saya mencatatnya sebagai kompromi.