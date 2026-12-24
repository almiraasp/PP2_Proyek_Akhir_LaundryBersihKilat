-- ============================================================
-- data_uji.sql  |  Jalankan SETELAH schema.sql
-- Akun uji:  admin / admin123   (ADMIN)
--            petugas / petugas123 (PETUGAS)
-- ============================================================
USE bersih_kilat;

INSERT INTO pengguna (username, password_hash, nama_lengkap, peran) VALUES
('admin',   '65536:YmVyc2loa2lsYXQtYWRtMQ==:CnBz+q7fD7CB1/bIy5iscF3za5w20F2xu8P0/1yjZU0=', 'Administrator',  'ADMIN'),
('petugas', '65536:YmVyc2loa2lsYXQtcHRnMQ==:ta0ME5HSHjfDT89grRLK+2af+0A6kNWl/cy0kaaNbXY=', 'Petugas Kasir', 'PETUGAS');

INSERT INTO pelanggan (nama, telepon, alamat) VALUES
('Budi Santoso', '081234567890', 'Jl. Melati No. 5'),
('Siti Aminah',  '085612345678', 'Jl. Kenanga No. 12'),
('Rudi Hartono', '082198765432', 'Jl. Mawar No. 3');

INSERT INTO layanan (kode, nama, jenis, kecepatan, tarif, faktor_kecepatan, minimum_kg, estimasi_hari) VALUES
('KIL-REG', 'Cuci Kiloan Reguler', 'KILOAN', 'REGULER',  7000, 1.00, 1.00, 3),
('KIL-EXP', 'Cuci Kiloan Express', 'KILOAN', 'EXPRESS',  7000, 1.50, 1.00, 1),
('SAT-SLM', 'Selimut Satuan',      'SATUAN', 'REGULER', 15000, 1.00, 1.00, 3),
('SAT-BDC', 'Bedcover Satuan',     'SATUAN', 'REGULER', 25000, 1.00, 1.00, 4),
('SAT-SLX', 'Selimut Express',     'SATUAN', 'EXPRESS', 15000, 1.50, 1.00, 1);

-- Contoh transaksi lama (status berbeda) agar laporan per status & pendapatan punya data
INSERT INTO transaksi (no_nota, id_pelanggan, id_pengguna, tgl_masuk, tgl_estimasi, status, total, total_dibayar) VALUES
('BK-20261210-0001', 1, 2, '2026-12-10 09:00:00', '2026-12-13', 'DIAMBIL',   24500, 24500),
('BK-20261214-0001', 2, 2, '2026-12-14 10:30:00', '2026-12-17', 'SIAP',      36750, 10000),
('BK-20261216-0001', 3, 2, '2026-12-16 14:15:00', '2026-12-19', 'DICUCI',    30000, 0);

INSERT INTO detail_transaksi (id_transaksi, id_layanan, berat_kg, jumlah, tarif_saat_transaksi, faktor_saat_transaksi, subtotal) VALUES
(1, 1, 3.50, NULL,  7000, 1.00, 24500),
(2, 2, 3.50, NULL,  7000, 1.50, 36750),
(3, 3, NULL, 2,    15000, 1.00, 30000);

INSERT INTO pembayaran (id_transaksi, id_pengguna, tgl_bayar, tahap, metode, jumlah) VALUES
(1, 2, '2026-12-13 16:00:00', 'SAAT_AMBIL', 'TUNAI', 24500),
(2, 2, '2026-12-14 10:35:00', 'DI_MUKA',    'TUNAI', 10000);

INSERT INTO riwayat_status (id_transaksi, status_lama, status_baru, waktu, id_pengguna) VALUES
(1, NULL,        'DITERIMA',  '2026-12-10 09:00:00', 2),
(1, 'DITERIMA',  'DICUCI',    '2026-12-10 11:00:00', 2),
(1, 'DICUCI',    'DISETRIKA', '2026-12-11 09:00:00', 2),
(1, 'DISETRIKA', 'SIAP',      '2026-12-12 09:00:00', 2),
(1, 'SIAP',      'DIAMBIL',   '2026-12-13 16:00:00', 2),
(2, NULL,        'DITERIMA',  '2026-12-14 10:30:00', 2),
(2, 'DITERIMA',  'DICUCI',    '2026-12-14 12:00:00', 2),
(2, 'DICUCI',    'DISETRIKA', '2026-12-15 08:00:00', 2),
(2, 'DISETRIKA', 'SIAP',      '2026-12-16 08:00:00', 2),
(3, NULL,        'DITERIMA',  '2026-12-16 14:15:00', 2),
(3, 'DITERIMA',  'DICUCI',    '2026-12-17 08:00:00', 2);

INSERT INTO pengambilan (id_transaksi, id_pengguna, tgl_ambil, nama_pengambil) VALUES
(1, 2, '2026-12-13 16:00:00', 'Budi Santoso');
