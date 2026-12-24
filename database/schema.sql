-- ============================================================
-- schema.sql  |  Laundry Kiloan "Bersih Kilat" (SK-04)
-- MySQL 8 / MariaDB 10.4+ (Laragon)  |  Engine InnoDB, utf8mb4
-- ============================================================
DROP DATABASE IF EXISTS bersih_kilat;
CREATE DATABASE bersih_kilat CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bersih_kilat;

CREATE TABLE pengguna (
    id_pengguna    INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(30)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,              -- format: iterasi:salt_b64:hash_b64 (PBKDF2)
    nama_lengkap   VARCHAR(100) NOT NULL,
    peran          ENUM('ADMIN','PETUGAS') NOT NULL,
    aktif          TINYINT(1)   NOT NULL DEFAULT 1,
    dibuat_pada    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id_pelanggan   INT AUTO_INCREMENT PRIMARY KEY,
    nama           VARCHAR(100) NOT NULL,
    telepon        VARCHAR(15)  NOT NULL UNIQUE,       -- pencegahan data ganda
    alamat         VARCHAR(255) NULL,
    dibuat_pada    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE layanan (
    id_layanan        INT AUTO_INCREMENT PRIMARY KEY,
    kode              VARCHAR(10)  NOT NULL UNIQUE,
    nama              VARCHAR(80)  NOT NULL,
    jenis             ENUM('KILOAN','SATUAN')      NOT NULL,   -- penentu subclass Layanan
    kecepatan         ENUM('REGULER','EXPRESS')    NOT NULL,
    tarif             DECIMAL(12,2) NOT NULL CHECK (tarif > 0), -- per kg (KILOAN) / per item (SATUAN)
    faktor_kecepatan  DECIMAL(4,2)  NOT NULL DEFAULT 1.00,      -- REGULER=1.00, EXPRESS=1.50
    minimum_kg        DECIMAL(5,2)  NOT NULL DEFAULT 1.00,      -- hanya dipakai KILOAN
    estimasi_hari     TINYINT       NOT NULL DEFAULT 3,
    aktif             TINYINT(1)    NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE transaksi (
    id_transaksi   INT AUTO_INCREMENT PRIMARY KEY,
    no_nota        VARCHAR(20)  NOT NULL UNIQUE,       -- contoh: BK-20261218-0001
    id_pelanggan   INT NOT NULL,
    id_pengguna    INT NOT NULL,                        -- petugas penerima
    tgl_masuk      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tgl_estimasi   DATE     NOT NULL,
    status         ENUM('DITERIMA','DICUCI','DISETRIKA','SIAP','DIAMBIL') NOT NULL DEFAULT 'DITERIMA',
    total          DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_dibayar  DECIMAL(12,2) NOT NULL DEFAULT 0,    -- denormalisasi, diperbarui saat pembayaran
    catatan        VARCHAR(255) NULL,
    CONSTRAINT fk_trx_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    CONSTRAINT fk_trx_pengguna  FOREIGN KEY (id_pengguna)  REFERENCES pengguna(id_pengguna),
    INDEX idx_trx_status (status),
    INDEX idx_trx_tgl (tgl_masuk)
) ENGINE=InnoDB;

CREATE TABLE detail_transaksi (
    id_detail      INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi   INT NOT NULL,
    id_layanan     INT NOT NULL,
    berat_kg       DECIMAL(6,2) NULL,                   -- terisi untuk KILOAN
    jumlah         INT          NULL,                   -- terisi untuk SATUAN
    tarif_saat_transaksi DECIMAL(12,2) NOT NULL,        -- snapshot harga
    faktor_saat_transaksi DECIMAL(4,2) NOT NULL,
    subtotal       DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_det_trx FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE,
    CONSTRAINT fk_det_lay FOREIGN KEY (id_layanan)   REFERENCES layanan(id_layanan)
) ENGINE=InnoDB;

CREATE TABLE pembayaran (
    id_pembayaran  INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi   INT NOT NULL,
    id_pengguna    INT NOT NULL,
    tgl_bayar      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tahap          ENUM('DI_MUKA','SAAT_AMBIL') NOT NULL,
    metode         ENUM('TUNAI','TRANSFER','QRIS') NOT NULL DEFAULT 'TUNAI',
    jumlah         DECIMAL(12,2) NOT NULL CHECK (jumlah > 0),
    CONSTRAINT fk_byr_trx FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi),
    CONSTRAINT fk_byr_usr FOREIGN KEY (id_pengguna)  REFERENCES pengguna(id_pengguna),
    INDEX idx_byr_tgl (tgl_bayar)
) ENGINE=InnoDB;

CREATE TABLE riwayat_status (
    id_riwayat     INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi   INT NOT NULL,
    status_lama    ENUM('DITERIMA','DICUCI','DISETRIKA','SIAP','DIAMBIL') NULL,
    status_baru    ENUM('DITERIMA','DICUCI','DISETRIKA','SIAP','DIAMBIL') NOT NULL,
    waktu          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_pengguna    INT NOT NULL,
    catatan        VARCHAR(255) NULL,
    CONSTRAINT fk_rs_trx FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE,
    CONSTRAINT fk_rs_usr FOREIGN KEY (id_pengguna)  REFERENCES pengguna(id_pengguna)
) ENGINE=InnoDB;

CREATE TABLE pengambilan (
    id_pengambilan INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi   INT NOT NULL UNIQUE,                 -- satu nota hanya diambil sekali
    id_pengguna    INT NOT NULL,
    tgl_ambil      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    nama_pengambil VARCHAR(100) NOT NULL,
    catatan        VARCHAR(255) NULL,
    CONSTRAINT fk_amb_trx FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi),
    CONSTRAINT fk_amb_usr FOREIGN KEY (id_pengguna)  REFERENCES pengguna(id_pengguna)
) ENGINE=InnoDB;
