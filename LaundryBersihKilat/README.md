# Bersih Kilat — Aplikasi Desktop Laundry Kiloan (SK-04)

Aplikasi desktop berbasis Java Swing untuk mencatat penerimaan cucian, proses pengerjaan, pembayaran, dan pengambilan di Laundry "Bersih Kilat". Aplikasi mencegah cucian tertukar (nomor nota + aturan pengambilan) dan menampilkan daftar cucian yang belum diambil.
Proyek akhir mata kuliah Praktikum Pemrograman II.

## Fitur Utama

- Login dengan kata sandi ter-hash (PBKDF2), dua peran: **ADMIN** dan **PETUGAS**.
- Empat proses bisnis saling terkait: **Penerimaan → Pengerjaan → Pembayaran → Pengambilan**.
- Layanan kiloan/satuan, reguler/express (hierarki `Layanan` → `LayananKiloan` / `LayananSatuan`, method `hitungBiaya()` di-override).
- Validasi input, pencarian dari database, dan laporan berparameter (pendapatan per rentang tanggal; daftar cucian per status) dengan pratinjau dan cetak Swing.
- Akses database di thread latar (`SwingWorker`) sehingga GUI tidak membeku.

## Teknologi

| Komponen | Versi |
|---|---|
| JDK | 17 atau lebih baru (disarankan 17 LTS / 21 LTS) |
| Database | MySQL 8 / MariaDB lewat **Laragon** |
| Driver | MySQL Connector/J 8.x (file `.jar`) |
| UI | Java Swing |
| Library lain | **Tidak ada** |

## Struktur Proyek

```text
LaundryBersihKilat/
├── Source Packages/ 
│   ├── <default package>/
│   │   └── build.xml          
│   ├── laundry/
│   │   └── Main.java          
│   ├── laundry.config       
│   ├── laundry.dao        
│   ├── laundry.model         
│   ├── laundry.report       
│   ├── laundry.service         
│   ├── laundry.util         
│   └── laundry.view          
├── Test Packages/
├── Libraries/
│   └── JDK 26 (Default)
├── Test Libraries/
├── pom.xml                    
├── .gitignore                 
└── README.md                  

## 1. Setup JDK

1. Unduh dan pasang JDK 17+ (mis. Temurin atau Oracle JDK).
2. Atur `JAVA_HOME` ke folder JDK, lalu tambahkan `%JAVA_HOME%\bin` ke `PATH` (Windows).
3. Verifikasi di terminal:

   ```bash
   java -version
   javac -version
   ```

   Keduanya harus menampilkan versi 17 atau lebih tinggi.

## 2. Setup Database (Laragon)

1. Buka **Laragon** → klik **Start All** (pastikan MySQL berjalan di port 3306).
2. Impor skema dan data uji. Pilih salah satu cara:

   **Lewat terminal Laragon** (menu *Terminal*):

   ```bash
   mysql -u root -p < db/schema.sql
   mysql -u root -p < db/data_uji.sql
   ```

   (Laragon bawaan biasanya tanpa kata sandi: cukup tekan Enter, atau hapus `-p`.)

   **Lewat HeidiSQL / phpMyAdmin:** buka koneksi → *Run SQL file* / *Import* → pilih `schema.sql` terlebih dahulu, lalu `data_uji.sql`.

3. `schema.sql` membuat ulang database `bersih_kilat` (**menghapus database lama bernama sama**). Jangan dijalankan pada database yang berisi data penting.
4. Pastikan ada 8 tabel: `pengguna, pelanggan, layanan, transaksi, detail_transaksi, pembayaran, riwayat_status, pengambilan`.

   ```sql
   USE bersih_kilat; SHOW TABLES;
   ```

### Akun uji

| Username | Kata sandi | Peran |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `petugas` | `petugas123` | PETUGAS |

> Ganti kata sandi ini sebelum aplikasi dipakai di luar keperluan uji.

## 3. Konfigurasi `db.properties`

1. Salin templat:

   ```bash
   cp db.properties.example db.properties        # Windows: copy db.properties.example db.properties
   ```

2. Sesuaikan isinya:

   ```properties
   db.url=jdbc:mysql://localhost:3306/bersih_kilat?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=utf8
   db.user=root
   db.password=
   ```

3. `db.properties` berisi kredensial lokal dan **tidak boleh di-commit** (sudah ada di `.gitignore`). Letakkan di folder kerja tempat aplikasi dijalankan (root proyek).

## 4. Unduh MySQL Connector/J

1. Unduh *Platform Independent* ZIP dari situs resmi MySQL (<https://dev.mysql.com/downloads/connector/j/>).
2. Ekstrak, lalu salin `mysql-connector-j-8.x.x.jar` ke folder `lib/`.

## 5. Build dan Jalankan

### A0. Skrip siap pakai

```bash
./build.sh run         # Linux/macOS: kompilasi lalu jalankan
build.bat run          # Windows
./build.sh selfcheck   # uji mandiri tanpa database (62 pemeriksaan)
```

### A. Lewat terminal (tanpa IDE)

Windows (PowerShell / CMD):

```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib\*" -d out @sources.txt
java -cp "out;lib\*" com.bersihkilat.App
```

Linux / macOS:

```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
java -cp "out:lib/*" com.bersihkilat.App
```

Jalankan dari **root proyek** agar `db.properties` terbaca.

### B. Lewat IDE (NetBeans / IntelliJ / Eclipse)

1. Buka folder proyek, set *Source root* ke `src`.
2. Pilih *New Project -> Java with Ant -> Java Project with Existing Sources*, tambahkan folder `src` sebagai Source Package Folder. Tambahkan `lib/mysql-connector-j-8.x.x.jar` ke *Libraries*.
3. Set *Working directory* ke root proyek (agar `db.properties` ditemukan).
4. Jalankan kelas `com.bersihkilat.App`.

### C. Membuat JAR yang bisa dijalankan (opsional)

```bash
printf "Main-Class: com.bersihkilat.App\nClass-Path: lib/mysql-connector-j-8.x.x.jar\n" > manifest.txt
jar cfm BersihKilat.jar manifest.txt -C out .
java -jar BersihKilat.jar
```

Letakkan `BersihKilat.jar`, folder `lib/`, dan `db.properties` pada folder yang sama.

## 6. Cara Pakai Singkat

1. Login sebagai `petugas`.
2. **Pelanggan:** tambah/cari pelanggan.
3. **Penerimaan:** pilih pelanggan → tambah layanan (kg atau pcs) → isi bayar muka (opsional) → Simpan → nomor nota muncul.
4. **Pengerjaan:** pilih nota → ubah status berurutan `DICUCI` → `DISETRIKA` → `SIAP`.
5. **Pembayaran:** catat pembayaran sampai lunas.
6. **Pengambilan:** hanya aktif jika status `SIAP` dan lunas.
7. **Laporan:** isi parameter (rentang tanggal atau status) → Tampilkan → Preview → Cetak.

## 7. Pengujian

Skenario dan data uji tercantum pada `RANCANGAN_TEKNIS.md` bagian 5 (TC-01 s.d. TC-21). Impor ulang `data_uji.sql` sebelum mengulang pengujian.

## 8. Pemecahan Masalah

| Gejala | Penyebab umum | Solusi |
|---|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JAR connector tidak ada di classpath | Periksa `lib/` dan opsi `-cp` |
| `Communications link failure` | MySQL belum jalan / port salah | Start All di Laragon; cek port di `db.url` |
| `Access denied for user` | User/kata sandi salah | Perbaiki `db.user`/`db.password` |
| `Unknown database 'bersih_kilat'` | `schema.sql` belum diimpor | Impor `schema.sql` lalu `data_uji.sql` |
| `db.properties tidak ditemukan` | Aplikasi dijalankan dari folder lain | Jalankan dari root proyek / set working directory |
| Teks Indonesia rusak saat kompilasi | Encoding | Tambahkan `-encoding UTF-8` pada `javac` |
| Error zona waktu | `serverTimezone` kosong | Pertahankan `serverTimezone=Asia/Jakarta` |
| Pesan "Database tidak dapat diakses" | MySQL berhenti saat aplikasi berjalan | Nyalakan MySQL, ulangi aksi |

## 9. Lisensi dan Catatan

Dikembangkan untuk keperluan akademik. Seluruh kode ditulis dengan Java SE dan JDBC murni tanpa library pihak ketiga selain MySQL Connector/J.
