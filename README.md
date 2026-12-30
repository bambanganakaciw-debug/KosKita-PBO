# KosKita — Aplikasi Manajemen Kos Berbasis Desktop

Aplikasi desktop manajemen kos menggunakan **Java (JDK 22)**, **Java Swing**, dan **FlatLaf (`FlatLightLaf`)**, kompatibel 100% dengan **Apache NetBeans (Java with Ant / Standard Java Application)**. Seluruh data disimpan secara lokal ke folder `data/` menggunakan **Java File I/O (`Serializable` — `ObjectOutputStream` / `ObjectInputStream`)** tanpa database eksternal.

> **Tugas Besar PBO 2026 • Kelompok 7 • Telkom University**

---

## Struktur Package & Pembagian Anggota

| Package | Fitur | Penanggung Jawab (`@author`) |
| --- | --- | --- |
| `koskita.core` | Entry point, File I/O, Theme, Dashboard Pemilik & Penyewa | Integrasi Bersama (Kelompok 7) |
| `koskita.fitur1_akun` | Akun, Autentikasi, Login, Register, Pengaturan Akun | **Rafif Naufal Pratama** (103032400144) |
| `koskita.fitur2_kamar` | Model Kamar Standar/Eksklusif, Fasilitas, CRUD Kamar | **Muhammad Atha Aryasuta Hans** (103032400141) |
| `koskita.fitur3_pemesanan` | Katalog & Pemesanan Kamar, Kontrak Sewa | **Dedy Setia Wibowo** (103032400075) |
| `koskita.fitur4_pembayaran` | Tagihan, Denda Rp5.000/hari, Tunai/Transfer/E-Wallet, Struk `.txt` | **Gadi Rafa Shaquille** (103032400145) |
| `koskita.fitur5_keluhan` | Keluhan Penghuni, Notifikasi H-3/H-30, Broadcast | **Raffa Al Rasyid** (103032400031) |
| `koskita.fitur6_laporan` | Laporan Keuangan & Hunian, Ekspor `.txt` | **Hidayat Naufal Akhsan** (103032400058) |

Aset foto kamar dan gedung utama sudah tersimpan rapi di `src/assets/`.

---

## Cara Membuka & Menjalankan di NetBeans (Java with Ant)

### Opsi 1: Langsung Buka Project Ini (Disarankan)
Library `lib/flatlaf-3.5.4.jar` dan konfigurasi NetBeans (`nbproject/`) sudah disiapkan di dalam folder proyek:
1. Buka **Apache NetBeans IDE**.
2. Pilih **File → Open Project...** lalu arahkan ke folder `Project KOSKITA`.
3. Pastikan JDK proyek menggunakan **JDK 22** (klik kanan proyek → **Properties → Sources / Libraries**).
4. Klik tombol **Run Project (F6)** atau jalankan `koskita.core.Main`.

### Opsi 2: Jika Membuat Project Baru di NetBeans & Menambahkan `flatlaf.jar` Manual
1. Buat project baru: **File → New Project → Java with Ant → Java Application** (nama: `KosKita`).
2. Salin seluruh isi folder `src/` (termasuk folder `assets/` dan package `koskita/`) ke folder `src/` project NetBeans Anda.
3. Tambahkan library **FlatLaf**:
   - Klik kanan pada project di panel **Projects** → pilih **Properties**.
   - Pilih kategori **Libraries**.
   - Pada tab **Compile** → baris **Classpath**, klik tombol **`+` (Add JAR/Folder)**.
   - Pilih file `lib/flatlaf-3.5.4.jar` (atau unduh dari [Maven Central FlatLaf](https://repo1.maven.org/maven2/com/formdev/flatlaf/3.5.4/flatlaf-3.5.4.jar)).
   - Klik **OK**.
4. Atur Main Class di **Properties → Run → Main Class**: `koskita.core.Main`.
5. Tekan **F6** untuk menjalankan aplikasi.

---

## Akun Demo Awal (Seed Data Otomatis)

Saat pertama kali dijalankan (folder `data/` masih kosong), aplikasi otomatis membuat data awal berikut:

| Peran | Username | Password | Keterangan |
| --- | --- | --- | --- |
| **Pemilik** | `pemilik` | `123` | Pemilik KosKita Residence |
| **Penyewa** | `rafif` | `123` | Kontrak aktif di Kamar 101 + tagihan & keluhan dummy |
| **Penyewa** | `nadia` | `123` | Memiliki 1 pengajuan pemesanan menunggu (Kamar 201) |

- Kamar tersedia siap dipesan: **102, 105, 203, 205**.
- Seluruh perubahan data (tambah kamar, pemesanan, konfirmasi kontrak, pembayaran, keluhan, broadcast, ganti password) tersimpan otomatis di folder `data/*.dat`.
- Untuk mereset data kembali ke kondisi awal, cukup hapus isi folder `data/` lalu jalankan ulang aplikasi.
