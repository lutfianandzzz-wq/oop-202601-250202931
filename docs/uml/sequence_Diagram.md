# Sequence Diagram: Pengajuan Peminjaman (FR-2 dan FR-3)

Peserta diambil dari kelas nyata di kode: `Peminjaman`, `Aset`, `JadwalPeminjaman`, dan exception di paket `exception`.
Urutan pemeriksaan mengikuti kontrak Javadoc `JadwalPeminjaman.ajukan(...)` dan `docs/aturan-bisnis.md`:
(1) bentrok untuk aset yang sama, (2) kuota laptop, (3) baru ditambahkan.
`ajukan` masih `TODO minggu 9`, sehingga diagram ini adalah kontrak yang harus dipenuhi implementasinya nanti.
Bila implementasi minggu 9 berbeda, diagram ini diperbarui (docs/uml/README.md: diperbarui minggu 14).

## Skenario 1: pengajuan sukses

```mermaid
sequenceDiagram
    autonumber
    actor P as Peminjam
    participant PJ as :Peminjaman
    participant J as :JadwalPeminjaman
    participant A as :Aset

    P->>PJ: new Peminjaman(id, peminjam, aset, mulai, selesai)
    Note right of PJ: validasi: semua data terisi,<br/>selesai harus setelah mulai
    PJ-->>P: peminjaman (status DIAJUKAN)
    P->>J: ajukan(peminjaman)
    J->>J: bentrok(peminjaman)
    J-->>J: false
    opt aset berjenis LAPTOP
        J->>PJ: getAset()
        PJ-->>J: aset
        J->>A: getJenis()
        A-->>J: LAPTOP
        J->>J: hitung laptop aktif (DISETUJUI atau DIPINJAM) milik peminjam
        Note right of J: jumlah aktif < kuotaLaptop()
    end
    J->>J: tambah(peminjaman)
    J-->>P: selesai tanpa exception
```

## Skenario 2: pengajuan bentrok

```mermaid
sequenceDiagram
    autonumber
    actor P as Peminjam
    participant PJ as :Peminjaman
    participant J as :JadwalPeminjaman

    P->>PJ: new Peminjaman(id, peminjam, aset, mulai, selesai)
    PJ-->>P: peminjaman (status DIAJUKAN)
    P->>J: ajukan(peminjaman)
    J->>J: bentrok(peminjaman)
    alt bentrok = true (aset sama, rentang waktu tumpang tindih)
        J-->>P: throw PeminjamanBentrokException (pesan menyebut aset)
        Note over J: peminjaman TIDAK ditambahkan ke daftar
    else bentrok = false
        J->>J: tambah(peminjaman)
        J-->>P: selesai tanpa exception
    end
```

## Skenario 3 (tambahan): kuota laptop habis

```mermaid
sequenceDiagram
    autonumber
    actor P as Peminjam
    participant J as :JadwalPeminjaman
    participant A as :Aset

    P->>J: ajukan(peminjaman laptop)
    J->>J: bentrok(peminjaman)
    J-->>J: false
    J->>A: getJenis()
    A-->>J: LAPTOP
    alt laptop aktif milik peminjam >= kuotaLaptop()
        J-->>P: throw KuotaHabisException (pesan menyebut peminjam dan kuota)
    else masih di bawah kuota
        J->>J: tambah(peminjaman)
        J-->>P: selesai tanpa exception
    end
```