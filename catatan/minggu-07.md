# Catatan Minggu 7: Koleksi

## Yang saya kerjakan
Saya mengisi empat method di `JadwalPeminjaman`: `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus`.
`bentrok` memeriksa aset yang sama dengan rumus `mulaiBaru < selesaiAda && mulaiAda < selesaiBaru`.
`semuaUrutMulai` mengurutkan salinan daftar dengan `Comparator.comparing(Peminjaman::getMulai)`.
`perAset` mengelompokkan dengan `Collectors.groupingBy` menurut kode aset, dan `hapus` memakai `removeIf` pada id.
Saya juga menulis 13 tes di `mahasiswa/BatasBentrokTest.java` untuk keputusan batas waktu dan status.

## Keputusan desain
- Batas waktu (A-01): selesai sama dengan mulai tidak bentrok, karena rentang setengah terbuka.
  Aset yang kembali pukul 11:00 bisa langsung dipinjam orang berikutnya.
- Status (A-07): DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak menempati jadwal, sedangkan DIAJUKAN, DISETUJUI,
  DIPINJAM, dan TERLAMBAT menempati. Daftarnya disimpan sebagai `Set.of(...)` karena yang dicari hanya "termasuk atau tidak".
- Struktur data internal tetap satu `List<Peminjaman>`. `Map` hanya dibuat saat `perAset()` dipanggil, jadi tidak ada dua
  struktur yang harus dijaga sinkron. Kekurangannya `bentrok` memeriksa seluruh daftar (O(n)), yang cukup untuk data di memori.
- `semuaUrutMulai` mengembalikan salinan supaya pemanggil tidak bisa mengubah daftar asli dari luar.

## Kendala
(ISI SENDIRI: apa yang sulit dan bagaimana Anda mengatasinya, misalnya memahami rumus tumpang tindih
atau cara kerja `Comparator` dan `groupingBy`.)

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: `JadwalPeminjaman` (empat method) dan `BatasBentrokTest`.
- Satu hal yang saya pahami lebih baik sekarang: rentang waktu dihitung setengah terbuka, yaitu mulai termasuk
  dan selesai tidak termasuk. Karena itu 09:00-11:00 dan 11:00-13:00 pada aset yang sama tidak bentrok,
  sebab rumusnya `mulaiA < selesaiB && mulaiB < selesaiA`, dan pada kasus itu `11:00 < 11:00` bernilai false.
  Dengan aturan ini aset yang kembali pukul 11:00 bisa langsung dipinjam orang berikutnya.