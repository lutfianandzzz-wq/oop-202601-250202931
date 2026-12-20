# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya mengisi `AsetFactory.buat` (pola Factory) di package `factory`. Method ini membuat `Ruang`, `Laptop`, atau `AlatLab` dari `JenisAset` memakai `switch` dan `yield`. Masukan yang tidak valid ditolak dengan `IllegalArgumentException`: jenis null, jumlah atribut salah (`wajibJumlah`), kapasitas yang bukan angka (`angka`), dan nama tingkat risiko yang tidak dikenal (`risiko`). Di `LayananDenda` (pola Strategy), saya membuat konstruktor yang menerima `AturanDenda` dan menolak nilai null, sehingga aturan denda disuntikkan dari luar. Saya juga menulis tes buatan sendiri di folder `mahasiswa/`, termasuk `AsetFactoryTest`, sehingga jumlahnya melebihi syarat minimal 8 tes.

## Keputusan desain
- `AsetFactory` memakai konstruktor `private` dan method `static`, sehingga tidak bisa dibuat objeknya dan menjadi satu pintu pembuatan aset.
- `switch` pada `JenisAset` dipilih karena bila jenis aset baru ditambahkan, compiler memaksa saya menanganinya.
- Nama tingkat risiko harus persis nama enum (`TINGGI`, bukan `tinggi`), konsisten dengan keputusan A-08 yang tidak menormalisasi masukan.
- Atribut `null` diperlakukan sebagai daftar kosong, sehingga hasilnya tetap `IllegalArgumentException` dan bukan `NullPointerException`.
- `LayananDenda` tidak membuat aturan sendiri. Karena aturan disuntikkan lewat konstruktor, `DendaFlat` dan `DendaProgresif` bisa dipertukarkan tanpa mengubah `LayananDenda`.

## Penanganan masukan dan pola desain
- Validasi dilakukan di awal method, sebelum objek aset dibuat, sehingga kegagalan tidak menghasilkan objek yang setengah jadi.
- Pesan exception menyebut data terkait (jenis aset, jumlah atribut yang dibutuhkan dan diberikan, nilai yang salah), sehingga mudah ditelusuri saat debugging maupun diuji.
- Factory memisahkan "cara membuat objek" dari kode pemakai, sedangkan Strategy memisahkan "cara menghitung denda" dari kelas yang memakainya.

## Kendala
Awalnya `AsetFactory.java` banyak bergaris merah karena salah ketik: `Integer.persenInt` seharusnya `Integer.parseInt`, ada tanda `;` yang nyasar setelah `catch (...)`, `IllegalArgumenException` kurang huruf `t`, dan method `risiko` belum saya buat. Penutup `switch` juga hilang: setelah `case ALAT_LAB` harus ada `};` lalu `}` penutup method `buat`. Saya mengatasinya dengan membandingkan kode saya baris demi baris dan memeriksa panel Problems sampai error di berkas itu hilang.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: kerangka `AsetFactory` dan `LayananDenda`, `AsetFactoryTest`.
- Prompt utama: "apa yang harus saya kerjakan di week 10"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya mengetik sendiri `AsetFactory` mengikuti kerangka dari AI, lalu memperbaiki kesalahan ketik dan kurung kurawal sampai error hilang. Pesan exception di `wajibJumlah` saya beri spasi supaya terbaca jelas. Saya tidak memakai tes dan laporan dari AI apa adanya, tetapi menyesuaikan isi laporan dengan pengalaman saya.
- Satu hal yang saya pahami lebih baik sekarang: perbedaan Factory dan Strategy, yaitu Factory menentukan kelas apa yang dibuat dari sebuah jenis, sedangkan Strategy menentukan perilaku apa yang dipakai. Saya juga paham mengapa memeriksa masukan di awal method menjaga objek tetap konsisten.