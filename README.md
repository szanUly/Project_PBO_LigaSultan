# LigaSultan: Sistem Lelang Barang Elektronik dan Kendaraan Berbasis Java Swing

LigaSultan adalah aplikasi lelang desktop dengan dua aktor, yaitu **pembeli** dan **admin**. Aplikasi ini dibuat dengan Java Swing, JDBC, dan MySQL sebagai Tugas Besar Praktikum Pemrograman Berorientasi Objek, Semester Ganjil 2026, Program Studi Teknik Informatika, Universitas Mataram.

## Anggota Kelompok

**Kelompok 4**

| No | Nama | NIM | Panggilan | Tim |
|---|---|---|---|---|
| 1 | Sri Zul'aini Ulya | F1D02410096 | Ulya | Admin |
| 2 | Baiq Febylia Eka Ningrum | F1D02410109 | Feby | Pembeli |
| 3 | Lalu Ahmad Faiz Haqiqi | F1D02410117 | Faiz | Admin |
| 4 | Waritsa Wulan Ramadanis | F1D02410136 | Waritsa | Pembeli |

**Asisten Pembimbing:** I Nyoman Swardi Jaya Putra (F1D02310057)

## Fitur

### Pembeli

- **Login dan daftar otomatis:** jika nama belum terdaftar, akun langsung dibuat.
- **Katalog lelang real-time:** harga tertinggi, pemenang sementara, dan sisa waktu diperbarui setiap 1 detik.
- **Quick Bid:** menawar langsung sebesar nominal minimal berikutnya.
- **Tawar manual:** atur nominal dengan tombol `+` dan `−`, lalu tekan **Ajukan Tawaran**. Tombol `−` nonaktif pada nominal minimal.
- **Batas token:** maksimal 10 tawaran per barang untuk setiap pembeli.
- **Riwayat dan jumlah bid:** menampilkan riwayat tawaran barang terpilih dan jumlah tawaran milik sendiri.
- **Peringatan penawar tertinggi:** pembeli tidak bisa menawar lagi selama masih menjadi penawar tertinggi.
- **Daftar pemenang:** melihat hasil lelang yang sudah selesai.

### Admin

- **Login admin:** dari halaman yang sama dengan pembeli, password diverifikasi dengan hash SHA-256.
- **Kelola barang:** tambah dan hapus barang, serta atur harga awal dan durasi (jam, menit, detik).
- **Kontrol lelang:** perpanjang waktu, reset paksa, dan selesaikan lelang.
- **Histori bid:** melihat riwayat tawaran berdasarkan ID barang.
- **Kelola pembeli:** mengubah status akun (`AKTIF` / `DIBLOKIR`) dan password.

### Aturan Kenaikan Tawaran

| Kategori | Kenaikan minimal |
|---|---|
| Elektronik | Rp25.000 |
| Kendaraan | 5% dari harga tertinggi (dibulatkan ke atas per Rp1.000), minimal Rp50.000 |

## Halaman Aplikasi

Aplikasi memiliki **4 halaman (window)**.

| No | Halaman | Class | Isi |
|---|---|---|---|
| 1 | Halaman Awal | `HalamanAwalFrame` | Login/daftar pembeli, login admin, dan tombol Daftar Pemenang |
| 2 | Arena Lelang | `ArenaLelangFrame` | Katalog, riwayat tawaran, info token, dan tombol bid |
| 3 | Panel Admin | `AdminFrame` | 3 tab: **Kelola Barang**, **Histori Bid**, **Kelola Pembeli** |
| 4 | Daftar Pemenang | `DaftarPemenangFrame` | Barang selesai, harga akhir, dan pemenang |

## Struktur Class

Terdiri dari **15 tipe**: 14 class dan 1 interface.

```
├── model/
│   ├── BarangLelang          (abstract class)
│   ├── BarangElektronik
│   ├── BarangKendaraan
│   ├── Pembeli
│   └── RiwayatBid
├── dao/
│   ├── KoneksiDB
│   ├── LelangDAO             (interface)
│   └── LelangDAOImpl
├── thread/
│   ├── ProsesBidRunnable
│   └── SinkronisasiDataThread
├── view/
│   ├── HalamanAwalFrame
│   ├── ArenaLelangFrame
│   ├── AdminFrame
│   └── DaftarPemenangFrame
└── Main
```

## Pembagian Tugas

### Tim Admin

| Anggota | Class | Tugas |
|---|---|---|
| **Faiz** | `BarangLelang`, `BarangElektronik`, `BarangKendaraan` | Model barang: atribut, getter/setter, `hitungMinimalBidBerikutnya()`, `getKategori()`, `getInfoSpesifik()`. Elektronik memakai kelipatan 25.000, kendaraan memakai kenaikan 5%. |
| | `AdminFrame` | GUI admin: login admin, mengelola barang lelang (tambah dan hapus digabung), mengelola daftar pembeli, perpanjang waktu, reset, dan paksa selesai. |
| **Ulya** | `KoneksiDB` | Koneksi JDBC ke `db_ligasultan`. |
| | `LelangDAO`, `LelangDAOImpl` | Semua query: CRUD barang, kelola pembeli, perpanjang waktu, reset dan paksa selesai, histori lelang, histori bid per pembeli per barang, serta query bid atomik untuk sisi pembeli. |
| | `DaftarPemenangFrame` | GUI histori lelang dan pemenang. |

### Tim Pembeli

| Anggota | Class | Tugas |
|---|---|---|
| **Waritsa** | `Pembeli`, `RiwayatBid` | Model pembeli (`idPembeli`, `namaPembeli`, `password`, `sisaToken`, `statusAkun`) dan model riwayat tawaran sesuai relasi Menawar (`idBarang`, `namaPenawar`, `nominalBid`, `waktuBid`). |
| | `ArenaLelangFrame` | GUI arena: katalog dan info bid real-time, tombol `+`/`−` (`−` nonaktif di nominal minimal), jumlah bid sendiri, dan popup peringatan penawar tertinggi. |
| **Feby** | `ProsesBidRunnable` | Thread bid: kirim bid ke DAO, tangani bid bersamaan, dan tampilkan hasilnya lewat `SwingUtilities.invokeLater`. |
| | `SinkronisasiDataThread` | Thread yang memperbarui harga dan sisa waktu secara berkala dari database. |
| | `HalamanAwalFrame`, `Main` | `Main` membuka `HalamanAwalFrame`, lalu pengguna masuk ke arena pembeli atau Panel Admin sesuai akun. |

## Urutan Kerja

1. **Menyepakati interface `LelangDAO`.**
2. **Menyelesaikan model barang**
3. **Mengerjakan GUI dan thread secara paralel**
4. **Menggabungkan dan menguji**

## Konsep yang Diterapkan

| Konsep | Penerapan |
|---|---|
| Abstract class | `BarangLelang` |
| Inheritance | `BarangElektronik` dan `BarangKendaraan` |
| Polymorphism | `hitungMinimalBidBerikutnya()` berbeda untuk tiap kategori |
| Interface | `LelangDAO` diimplementasikan `LelangDAOImpl` |
| Encapsulation | Atribut model `private` dengan getter/setter |
| GUI | Java Swing |
| Multithreading | `SinkronisasiDataThread` dan `ProsesBidRunnable` |
| JDBC dan DAO pattern | `KoneksiDB`, `LelangDAO`, `PreparedStatement` |
| Penanganan konkurensi | Transaksi database dengan `SELECT ... FOR UPDATE` agar tawaran serentak tidak saling menimpa |

