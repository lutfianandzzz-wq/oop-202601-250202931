# Catatan Minggu 6: UML dan SOLID

## Yang saya kerjakan
Saya membuat Class Diagram (`docs/uml/class-diagram.md`) dari kode di modul `core`, lengkap dengan atribut, method, tipe, visibility,
paket, dan multiplicity. Saya juga membuat Sequence Diagram pengajuan peminjaman (`docs/uml/sequence-diagram.md`) untuk skenario
sukses dan skenario bentrok dengan fragmen `alt`, ditambah skenario kuota laptop. Penjelasan dua prinsip SOLID (OCP dan DIP)
ada di `docs/uml/solid.md`. Semua diagram memakai Mermaid supaya tampil langsung di GitHub.

## Keputusan desain
- Saya menggambar yang ada di kode, bukan yang ideal. Method yang masih `TODO` (misalnya `ajukan`, `bentrok`, `LayananDenda`) tetap
  digambar karena signature-nya sudah ada, dan sudah saya tandai di diagram.
- Sequence diagram `ajukan` mengikuti kontrak Javadoc dan `docs/aturan-bisnis.md` karena implementasinya baru dikerjakan minggu 9.
  Saya akan memperbarui diagram bila implementasi nanti berbeda.
- Hubungan `JadwalPeminjaman` dan `KatalogAset` ke isinya saya gambar sebagai aggregation, bukan composition, karena isinya dibuat
  di luar dan bisa hidup tanpa mereka. Di modul `core` saya tidak menemukan composition yang sebenarnya, jadi tidak saya paksakan.
- SOLID yang dipilih: OCP (hierarki `Aset` dan interface `AturanDenda`) dan DIP (`JdbcPeminjamanDAO` bergantung pada `AsetDAO`).

## Kendala
Saya sempat bingung menentukan letak berkas, karena Class Diagram dan Sequence Diagram harus ada di `docs/uml/`, sedangkan
catatan ada di `catatan/`. Saya juga ragu memilih alat: panduan membolehkan draw.io, PlantUML, atau Mermaid, dan saya
memakai Mermaid karena diagramnya bisa ditulis sebagai teks dan tampil langsung di GitHub. Pratinjau Markdown bawaan
VS Code tidak menggambar diagram Mermaid, jadi saya baru memastikan tampilannya setelah push ke GitHub. Satu hal lain yang
membuat saya berpikir lebih lama adalah membedakan aggregation dan composition untuk `JadwalPeminjaman` dan `KatalogAset`.
Saya memilih aggregation karena isinya dibuat di luar dan tetap bisa hidup tanpa jadwal atau katalog.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: draf `class-diagram.md`, `sequence-diagram.md`, `solid.md`.
- Satu hal yang saya pahami lebih baik sekarang: perbedaan aggregation dan composition. `JadwalPeminjaman` dan
  `KatalogAset` hanya menyimpan referensi ke `Peminjaman` dan `Aset` yang dibuat di luar, jadi isinya tetap bisa
  hidup tanpa mereka (aggregation). Saya juga memahami bahwa DIP memudahkan pengujian: `JdbcPeminjamanDAO`
  menerima interface `AsetDAO` lewat konstruktor, sehingga dalam tes bisa diganti objek tiruan tanpa database sungguhan.