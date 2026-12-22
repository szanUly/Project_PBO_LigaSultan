CREATE DATABASE IF NOT EXISTS db_ligasultan;
USE db_ligasultan;

-- Hapus tabel dari anak dulu supaya tidak kena error Foreign Key
DROP TABLE IF EXISTS riwayat_bid;
DROP TABLE IF EXISTS barang_elektronik;
DROP TABLE IF EXISTS barang_kendaraan;
DROP TABLE IF EXISTS barang_lelang;
DROP TABLE IF EXISTS pembeli;
DROP TABLE IF EXISTS admin;

CREATE TABLE admin (
    id_admin INT AUTO_INCREMENT PRIMARY KEY,
    nama_admin VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pembeli (
    id_pembeli INT AUTO_INCREMENT PRIMARY KEY,
    nama_pembeli VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    sisa_token INT NOT NULL DEFAULT 10,
    status_akun ENUM('AKTIF', 'DIBLOKIR') DEFAULT 'AKTIF'
) ENGINE=InnoDB;

CREATE TABLE barang_lelang (
    id_barang INT AUTO_INCREMENT PRIMARY KEY,
    id_admin INT DEFAULT NULL,
    nama_barang VARCHAR(150) NOT NULL,
    kategori ENUM('ELEKTRONIK', 'KENDARAAN') NOT NULL,
    harga_awal DECIMAL(15,2) NOT NULL,
    harga_tertinggi DECIMAL(15,2) NOT NULL,
    id_pembeli_pemenang INT DEFAULT NULL,
    batas_waktu DATETIME NOT NULL,
    status ENUM('BERJALAN', 'SELESAI') DEFAULT 'BERJALAN',
    FOREIGN KEY (id_admin) REFERENCES admin(id_admin) ON DELETE SET NULL,
    FOREIGN KEY (id_pembeli_pemenang) REFERENCES pembeli(id_pembeli) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Sub-tabel ISA dari barang_lelang
CREATE TABLE barang_elektronik (
    id_barang_elektronik INT AUTO_INCREMENT PRIMARY KEY,
    id_barang INT NOT NULL UNIQUE,
    kondisi VARCHAR(100) NOT NULL,
    kelengkapan_garansi VARCHAR(100) NOT NULL,
    FOREIGN KEY (id_barang) REFERENCES barang_lelang(id_barang) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE barang_kendaraan (
    id_barang_kendaraan INT AUTO_INCREMENT PRIMARY KEY,
    id_barang INT NOT NULL UNIQUE,
    jenis_kendaraan VARCHAR(50) NOT NULL,
    kelengkapan_surat VARCHAR(150) NOT NULL,
    FOREIGN KEY (id_barang) REFERENCES barang_lelang(id_barang) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE riwayat_bid (
    id_bid INT AUTO_INCREMENT PRIMARY KEY,
    id_barang INT NOT NULL,
    nama_penawar VARCHAR(100) NOT NULL,
    nominal_bid DECIMAL(15,2) NOT NULL,
    waktu_bid DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_barang) REFERENCES barang_lelang(id_barang) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Data awal
INSERT INTO admin (nama_admin, password) VALUES
('admin', SHA2('kel4', 256));

INSERT INTO pembeli (nama_pembeli, password, sisa_token, status_akun) VALUES
('Sultan A', '1234', 10, 'AKTIF'),
('Sultan B', '1234', 10, 'AKTIF');

INSERT INTO barang_lelang (id_barang, id_admin, nama_barang, kategori, harga_awal, harga_tertinggi, id_pembeli_pemenang, batas_waktu, status) VALUES
(1, 1, 'iPhone 15 Pro 256GB', 'ELEKTRONIK', 12000000.00, 12000000.00, NULL, DATE_ADD(NOW(), INTERVAL 2 HOUR), 'BERJALAN'),
(2, 1, 'Honda Vario 160 ABS 2024', 'KENDARAAN', 20000000.00, 20000000.00, NULL, DATE_ADD(NOW(), INTERVAL 3 HOUR), 'BERJALAN'),
(3, 1, 'ASUS ROG Zephyrus G14', 'ELEKTRONIK', 18000000.00, 18000000.00, NULL, DATE_ADD(NOW(), INTERVAL 1 HOUR), 'BERJALAN');

INSERT INTO barang_elektronik (id_barang, kondisi, kelengkapan_garansi) VALUES
(1, 'Bekas', 'Garansi iBox Resmi'),
(3, 'Bekas', 'Garansi Resmi 1 Thn');

INSERT INTO barang_kendaraan (id_barang, jenis_kendaraan, kelengkapan_surat) VALUES
(2, 'Motor', 'STNK + BPKB Lengkap');