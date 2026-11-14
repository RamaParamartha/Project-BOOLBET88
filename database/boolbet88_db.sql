-- Database: boolbet88_db
-- Aplikasi: BOOLBET88 (Java OOP + Swing + MySQL)

CREATE DATABASE IF NOT EXISTS boolbet88_db;
USE boolbet88_db;

-- 1. Tabel admin
DROP TABLE IF EXISTS `transaction`;
DROP TABLE IF EXISTS `player`;
DROP TABLE IF EXISTS `game`;
DROP TABLE IF EXISTS `admin`;

CREATE TABLE `admin` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `nama` VARCHAR(100) NOT NULL,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(50) NOT NULL,
    `divisi` VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Tabel player
CREATE TABLE `player` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `nama` VARCHAR(100) NOT NULL,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(50) NOT NULL,
    `saldo` DOUBLE NOT NULL DEFAULT 0.0,
    `status_akun` VARCHAR(20) NOT NULL DEFAULT 'Aktif'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Tabel game
CREATE TABLE `game` (
    `id_game` INT AUTO_INCREMENT PRIMARY KEY,
    `nama_game` VARCHAR(100) NOT NULL,
    `kategori` VARCHAR(20) NOT NULL, -- 'Slot' atau 'Table'
    `min_bet` DOUBLE NOT NULL,
    `jumlah_reel` INT NULL,
    `jenis_meja` VARCHAR(50) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Tabel transaction
CREATE TABLE `transaction` (
    `id_transaksi` INT AUTO_INCREMENT PRIMARY KEY,
    `id_player` INT NOT NULL,
    `id_game` INT NOT NULL,
    `jenis_transaksi` VARCHAR(20) NOT NULL, -- 'Deposit' atau 'Withdraw'
    `nominal` DOUBLE NOT NULL,
    `tanggal` VARCHAR(30) NOT NULL,
    CONSTRAINT `fk_transaction_player`
        FOREIGN KEY (`id_player`) REFERENCES `player` (`id`)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_transaction_game`
        FOREIGN KEY (`id_game`) REFERENCES `game` (`id_game`)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===================================================
-- DATA AWAL (SEED DATA)
-- ===================================================

-- Admin default
INSERT INTO `admin` (`id`, `nama`, `username`, `password`, `divisi`) VALUES
(1, 'Super Administrator', 'admin', 'admin123', 'Database & Risk');

-- 4 Data Player Awal
INSERT INTO `player` (`id`, `nama`, `username`, `password`, `saldo`, `status_akun`) VALUES
(1, 'Budi Santoso', 'budi88', 'budi123', 500000.0, 'Aktif'),
(2, 'Siti Rahma', 'siti_spin', 'siti123', 1250000.0, 'Aktif'),
(3, 'Agus Wijaya', 'agus_hoki', 'agus123', 250000.0, 'Suspend'),
(4, 'Dewi Lestari', 'dewi_queen', 'dewi123', 3000000.0, 'Aktif');

-- 4 Data Game Awal (2 Slot & 2 Table)
INSERT INTO `game` (`id_game`, `nama_game`, `kategori`, `min_bet`, `jumlah_reel`, `jenis_meja`) VALUES
(1, 'Gates of Olympus 88', 'Slot', 2000.0, 6, NULL),
(2, 'Sweet Bonanza 88', 'Slot', 1000.0, 5, NULL),
(3, 'Texas Holdem VIP', 'Table', 50000.0, NULL, 'Poker'),
(4, 'Dragon Tiger Baccarat', 'Table', 25000.0, NULL, 'Baccarat');

-- Beberapa Data Awal Transaksi
INSERT INTO `transaction` (`id_transaksi`, `id_player`, `id_game`, `jenis_transaksi`, `nominal`, `tanggal`) VALUES
(1, 1, 1, 'Deposit', 200000.0, '2026-11-10 10:30:00'),
(2, 1, 2, 'Withdraw', 50000.0, '2026-11-11 14:15:00'),
(3, 2, 3, 'Deposit', 500000.0, '2026-11-12 09:00:00'),
(4, 4, 4, 'Deposit', 1000000.0, '2026-11-13 16:45:00');
