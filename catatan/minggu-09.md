# Catatan Minggu 9: Exception Handling

## Yang saya kerjakan
Saya memperbaiki tiga kelas exception domain di package `exception` agar pesan error-nya jelas dan tidak lagi berisi `"TODO"`: `StatusTidakSahException` (memuat status asal dan tujuan), `PeminjamanBentrokException` (memuat kode aset), dan `KuotaHabisException` (memuat id peminjam dan angka kuota). Di `Peminjaman`, saya mengimplementasikan method `ubahStatus(StatusPeminjaman baru)` yang memvalidasi perpindahan status berdasarkan map `PERPINDAHAN_SAH` sesuai `docs/aturan-bisnis.md`, dan melempar `StatusTidakSahException(status, baru)` jika perpindahan tidak sah sehingga status lama tidak berubah. Di `JadwalPeminjaman`, saya mengerjakan method `ajukan` yang memeriksa bentrok jadwal serta kuota khusus peminjaman laptop (dihitung dari status `DISETUJUI` atau `DIPINJAM` milik peminjam yang sama).

## Keputusan desain
- Setiap exception domain dirancang sebagai subclass dari `AsetPinjamException` dengan konstruktor yang menerima data konteks langsung (seperti `StatusPeminjaman asal, StatusPeminjaman tujuan`) agar format pesan konsisten dan informatif.
- Validasi pada `ubahStatus` dilakukan sebelum baris `this.status = baru;` dieksekusi. Dengan begitu, ketika `StatusTidakSahException` dilempar (termasuk saat `baru == null`), objek `Peminjaman` tetap berada dalam keadaan konsisten (status asal tidak berubah).
- Pengecekan bentrok dan kuota di `ajukan` juga dilakukan sebelum data ditambahkan ke jadwal, sehingga kegagalan tidak meninggalkan data setengah jadi di jadwal.
  - Status `DIAJUKAN` tidak/ikut dihitung dalam kuota laptop.
  - Status `DITOLAK` dan `DIBATALKAN` tidak lagi menempati jadwal sehingga aset bisa diajukan kembali oleh peminjam lain pada rentang waktu tersebut.

## Penanganan exception dan konsistensi objek
- Dengan melempar exception sebelum mengubah field objek (`this.status` atau koleksi jadwal), program menerapkan prinsip konsistensi objek saat terjadi kegagalan (*atomicity* sederhana).
- Pesan exception dibuat spesifik menyebut data terkait (status asal–tujuan, kode aset, id peminjam, dan batas kuota) agar lebih mudah ditelusuri saat debugging maupun diuji di unit test.

## Kendala
Awalnya `Peminjaman.java` baris 78 bergaris merah karena konstruktor `StatusTidakSahException()` belum memiliki parameter `asal` dan `tujuan`, padahal di dalam `super(...)` sudah memakai variabel tersebut dan pemanggilnya mengirim `(status, baru)`. Selain itu, tipe `StatusPeminjaman` juga perlu di-import di `StatusTidakSahException.java`.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: perbaikan parameter konstruktor dan import di `StatusTidakSahException.java`, pengecekan error di `Peminjaman.java`.
- Satu hal yang saya pahami lebih baik sekarang: cara mencocokkan parameter konstruktor antara kelas exception dan tempat `throw`-nya, pentingnya melakukan validasi sebelum mengubah state objek agar data tetap konsisten saat exception dilempar.