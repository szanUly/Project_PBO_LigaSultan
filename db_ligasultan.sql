CREATE DATABASE IF NOT EXISTS db_ligasultan;
USE db_ligasultan;

DROP TABLE IF EXISTS riwayat_bid;
DROP TABLE IF EXISTS pembeli;
DROP TABLE IF EXISTS barang_lelang;

CREATE TABLE barang_lelang (
    id_barang INT AUTO_INCREMENT PRIMARY KEY,
    nama_barang VARCHAR(150) NOT NULL,
    kategori ENUM('ELEKTRONIK', 'KENDARAAN') NOT NULL,
    harga_awal DECIMAL(15,2) NOT NULL,
    harga_tertinggi DECIMAL(15,2) NOT NULL,
    pemenang_sementara VARCHAR(100) DEFAULT '-',
    batas_waktu DATETIME NOT NULL,
    status ENUM('BERJALAN', 'SELESAI') DEFAULT 'BERJALAN',
    kondisi VARCHAR(100) DEFAULT NULL,
    kelengkapan_garansi VARCHAR(100) DEFAULT NULL,
    jenis_kendaraan VARCHAR(50) DEFAULT NULL,
    kelengkapan_surat VARCHAR(150) DEFAULT NULL
) ENGINE=InnoDB;

CREATE TABLE pembeli (
    id_pembeli INT AUTO_INCREMENT PRIMARY KEY,
    nama_pembeli VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    sisa_token INT NOT NULL DEFAULT 10,
    status_akun ENUM('AKTIF', 'DIBLOKIR') DEFAULT 'AKTIF'
) ENGINE=InnoDB;

CREATE TABLE riwayat_bid (
    id_bid INT AUTO_INCREMENT PRIMARY KEY,
    id_barang INT NOT NULL,
    nama_penawar VARCHAR(100) NOT NULL,
    nominal_bid DECIMAL(15,2) NOT NULL,
    waktu_bid DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_barang) REFERENCES barang_lelang(id_barang) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS admin (
    id_admin INT AUTO_INCREMENT PRIMARY KEY,
    nama_admin VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

INSERT IGNORE INTO admin (nama_admin, password) VALUES
('admin', 'kel4');

UPDATE admin
SET password = SHA2('KEL4' ,256)
WHERE nama_admin ='admin';

INSERT INTO barang_lelang (nama_barang, kategori, harga_awal, harga_tertinggi, pemenang_sementara, batas_waktu, status, kondisi, kelengkapan_garansi, jenis_kendaraan, kelengkapan_surat) VALUES
('iPhone 15 Pro 256GB', 'ELEKTRONIK', 12000000.00, 12000000.00, '-', DATE_ADD(NOW(), INTERVAL 2 HOUR), 'BERJALAN', 'Bekas', 'Garansi iBox Resmi', NULL, NULL),
('Honda Vario 160 ABS 2024', 'KENDARAAN', 20000000.00, 20000000.00, '-', DATE_ADD(NOW(), INTERVAL 3 HOUR), 'BERJALAN', NULL, NULL, 'Motor', 'STNK + BPKB Lengkap'),
('ASUS ROG Zephyrus G14', 'ELEKTRONIK', 18000000.00, 18000000.00, '-', DATE_ADD(NOW(), INTERVAL 1 HOUR), 'BERJALAN', 'Bekas', 'Garansi Resmi 1 Thn', NULL, NULL);

INSERT INTO pembeli (nama_pembeli, password, sisa_token, status_akun) VALUES
('Sultan A', '1234', 10, 'AKTIF'),
('Sultan B', '1234', 10, 'AKTIF');
