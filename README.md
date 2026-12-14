# KARAOKE MANAGEMENT SYSTEM

Aplikasi desktop Karaoke Management System berbasis Java dan JavaFX untuk 
mengelola data room karaoke, pelanggan, dan transaksi pemesanan.

## 1. Deskripsi Aplikasi

Karaoke Management System merupakan aplikasi yang membantu petugas dalam 
mengelola operasional tempat karaoke. Aplikasi menyediakan fitur login, 
dashboard, pengelolaan room, pengelolaan pelanggan, serta transaksi pemesanan room.

Aplikasi menggunakan konsep Object-Oriented Programming (OOP), Separation of 
Concerns (SoC), dan Model-View-Controller (MVC).

Data aplikasi disimpan menggunakan serialisasi Java pada file 
`data_karaoke.dat`, sedangkan aktivitas dicatat pada `log_karaoke.txt`.

## 2. Fitur Aplikasi

- Login petugas.
- Dashboard ringkasan sistem.
- Melihat daftar room karaoke.
- Mengelola data pelanggan (Tambah, Ubah, Hapus, Cari).
- Mengelola kategori dan status pelanggan.
- Melakukan transaksi pemesanan room.
- Menghitung total biaya pemesanan berdasarkan durasi.
- Menyimpan dan memuat data secara otomatis.
- Mencatat aktivitas aplikasi.

## 3. Struktur Arsitektur MVC

### Model
Berisi data, aturan bisnis, dan validasi aplikasi.

Komponen:
- ManajemenKaraoke
- Pelanggan
- RoomKaraoke
- RoomRegular
- RoomVIP
- RoomFamily
- FasilitasKaraoke
- TransaksiPemesanan
- KaraokeException

### View
Berisi tampilan antarmuka menggunakan JavaFX FXML.

File:
- LoginView.fxml
- DashboardView.fxml
- form-pelanggan.fxml

### Controller
Menghubungkan Model dengan View dan menangani interaksi pengguna.

Komponen:
- LoginController
- DashboardController
- PelangganController

### Bootstrapper
KaraokeFXApp bertugas menginisialisasi aplikasi, memuat FXML, 
menghubungkan Controller dengan Model, serta mengatur perpindahan halaman.

## 4. Teknologi yang Digunakan

- Java Development Kit (JDK) 26
- JavaFX 27.0.1
- Apache NetBeans
- Apache Maven
- FXML
- Object-Oriented Programming
- Model-View-Controller (MVC)
- Java Serialization

## 5. Cara Menjalankan Aplikasi

1. Buka Apache NetBeans.
2. Buka proyek KaraokeSystem.
3. Pastikan JDK 26 telah digunakan.
4. Klik kanan proyek KaraokeSystem.
5. Pilih Clean and Build.
6. Pastikan muncul BUILD SUCCESS.
7. Klik kanan proyek.
8. Pilih Run.

### Akun Login Demo

Username: `admin`

Password: `1234`

## 6. Pengujian Model

Pengujian dilakukan menggunakan ModelTest.java tanpa membuka GUI JavaFX.

Pengujian mencakup:

1. Data awal kosong.
2. Tambah dan cari room.
3. Penolakan room duplikat.
4. Tambah dan cari pelanggan.
5. Validasi ID pelanggan.
6. Enkapsulasi koleksi.
7. Penyimpanan dan pemuatan data.

Hasil pengujian: **7 dari 7 pengujian berhasil (PASS).**

### Menjalankan ModelTest pada macOS

```bash
cd "/Users/febiangitacheria/NetBeansProjects/KaraokeSystem"

JDK26=$(/usr/libexec/java_home -v 26)

mkdir -p target/test-classes

"$JDK26/bin/javac" -cp target/classes -d target/test-classes src/test/java/com/mycompany/karaokesystem/test/ModelTest.java

"$JDK26/bin/java" -ea -cp "target/test-classes:target/classes" com.mycompany.karaokesystem.test.ModelTest
```

## 7. UI Black-Box Testing

| ID | Skenario Pengujian | Hasil yang Diharapkan |
|---|---|---|
| UI-01 | Login valid | Dashboard tampil |
| UI-02 | Login tidak valid | Pesan login gagal |
| UI-03 | Tambah pelanggan | Data berhasil disimpan |
| UI-04 | ID pelanggan duplikat | Data ditolak |
| UI-05 | Pemesanan valid | Total biaya dihitung |
| UI-06 | Pemesanan tidak valid | Validasi ditampilkan |
| UI-07 | Persistensi data | Data tetap tersedia |

## 8. Checklist Code Review

- [x] Model tidak bergantung pada JavaFX.
- [x] Controller dipisahkan berdasarkan tanggung jawab.
- [x] Validasi domain dipusatkan pada Model.
- [x] Getter koleksi menggunakan koleksi read-only.
- [x] File I/O menggunakan try-with-resources.
- [x] Penanganan exception dilakukan dengan baik.
- [x] Tampilan menggunakan FXML.
- [x] Dependency Injection diterapkan.
- [x] Pengujian Model berhasil dijalankan.

## 9. Tujuan Pengembangan

Pengembangan aplikasi ini bertujuan menerapkan prinsip Separation of Concerns, 
arsitektur MVC, refactoring, debugging, pengujian perangkat lunak, 
dan dokumentasi kode untuk meningkatkan kualitas serta pemeliharaan aplikasi.

## 10. Penutup

Karaoke Management System diharapkan dapat membantu pengelolaan operasional 
tempat karaoke secara lebih terstruktur melalui penerapan pemrograman 
berorientasi objek dan pemisahan tanggung jawab antara Model, View, dan Controller.