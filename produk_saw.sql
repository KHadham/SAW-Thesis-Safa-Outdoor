-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 16 Agu 2025 pada 18.29
-- Versi server: 10.4.27-MariaDB
-- Versi PHP: 8.1.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `produk_saw`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `hasil_saw`
--

CREATE TABLE `hasil_saw` (
  `id_hasil` int(11) NOT NULL,
  `id_produk` char(2) NOT NULL,
  `nilai_akhir` decimal(10,4) NOT NULL,
  `peringkat` int(11) NOT NULL,
  `calculated_by` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `hasil_saw`
--

INSERT INTO `hasil_saw` (`id_hasil`, `id_produk`, `nilai_akhir`, `peringkat`, `calculated_by`, `created_at`) VALUES
(1, 'A1', '0.8500', 1, 1, '2025-08-16 16:18:10'),
(2, 'A2', '0.7650', 2, 1, '2025-08-16 16:18:10'),
(3, 'A1', '0.7750', 1, 1, '2025-08-16 16:27:26'),
(4, 'A5', '0.7375', 2, 1, '2025-08-16 16:27:26'),
(5, 'A8', '0.7375', 3, 1, '2025-08-16 16:27:26'),
(6, 'A2', '0.7050', 4, 1, '2025-08-16 16:27:26'),
(7, 'A6', '0.7000', 5, 1, '2025-08-16 16:27:26'),
(8, 'A4', '0.6750', 6, 1, '2025-08-16 16:27:26'),
(9, 'A7', '0.6625', 7, 1, '2025-08-16 16:27:26'),
(10, 'A3', '0.6375', 8, 1, '2025-08-16 16:27:26');

-- --------------------------------------------------------

--
-- Struktur dari tabel `kriteria`
--

CREATE TABLE `kriteria` (
  `id_kriteria` char(2) NOT NULL,
  `nama_kriteria` varchar(50) NOT NULL,
  `atribut` enum('Benefit','Cost') NOT NULL,
  `bobot` decimal(5,2) NOT NULL COMMENT 'Dalam persentase',
  `created_by` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `kriteria`
--

INSERT INTO `kriteria` (`id_kriteria`, `nama_kriteria`, `atribut`, `bobot`, `created_by`, `created_at`, `updated_at`) VALUES
('C1', 'Harga', 'Cost', '30.00', NULL, '2025-08-16 16:02:46', '2025-08-16 16:05:39'),
('C2', 'Sistem Pembayaran', 'Benefit', '25.00', NULL, '2025-08-16 16:02:46', '2025-08-16 16:05:49'),
('C3', 'Merk', 'Benefit', '20.00', NULL, '2025-08-16 16:02:46', '2025-08-16 16:06:06'),
('C4', 'Diskon', 'Cost', '15.00', NULL, '2025-08-16 16:02:46', '2025-08-16 16:06:13');

-- --------------------------------------------------------

--
-- Struktur dari tabel `nilai_produk`
--

CREATE TABLE `nilai_produk` (
  `id_nilai_produk` int(11) NOT NULL,
  `id_produk` char(2) NOT NULL,
  `id_kriteria` char(2) NOT NULL,
  `id_nilai_standar` int(11) NOT NULL,
  `created_by` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `nilai_produk`
--

INSERT INTO `nilai_produk` (`id_nilai_produk`, `id_produk`, `id_kriteria`, `id_nilai_standar`, `created_by`, `created_at`, `updated_at`) VALUES
(1, 'A1', 'C1', 4, 1, '2025-08-16 16:17:22', '2025-08-16 16:17:22'),
(2, 'A1', 'C2', 4, 1, '2025-08-16 16:17:22', '2025-08-16 16:17:22'),
(3, 'A1', 'C3', 3, 1, '2025-08-16 16:17:22', '2025-08-16 16:17:22'),
(4, 'A1', 'C4', 2, 1, '2025-08-16 16:17:22', '2025-08-16 16:17:22'),
(5, 'A2', 'C1', 5, 1, '2025-08-16 16:18:03', '2025-08-16 16:18:03'),
(6, 'A2', 'C2', 4, 1, '2025-08-16 16:18:03', '2025-08-16 16:18:03'),
(7, 'A2', 'C3', 4, 1, '2025-08-16 16:18:03', '2025-08-16 16:18:03'),
(8, 'A2', 'C4', 4, 1, '2025-08-16 16:18:03', '2025-08-16 16:18:03'),
(9, 'A3', 'C1', 4, 1, '2025-08-16 16:26:09', '2025-08-16 16:26:09'),
(10, 'A3', 'C2', 3, 1, '2025-08-16 16:26:09', '2025-08-16 16:26:09'),
(11, 'A3', 'C3', 3, 1, '2025-08-16 16:26:09', '2025-08-16 16:26:09'),
(12, 'A3', 'C4', 4, 1, '2025-08-16 16:26:09', '2025-08-16 16:26:09'),
(13, 'A4', 'C1', 4, 1, '2025-08-16 16:26:27', '2025-08-16 16:26:27'),
(14, 'A4', 'C2', 4, 1, '2025-08-16 16:26:27', '2025-08-16 16:26:27'),
(15, 'A4', 'C3', 2, 1, '2025-08-16 16:26:27', '2025-08-16 16:26:27'),
(16, 'A4', 'C4', 3, 1, '2025-08-16 16:26:27', '2025-08-16 16:26:27'),
(17, 'A5', 'C1', 3, 1, '2025-08-16 16:26:40', '2025-08-16 16:26:40'),
(18, 'A5', 'C2', 3, 1, '2025-08-16 16:26:40', '2025-08-16 16:26:40'),
(19, 'A5', 'C3', 3, 1, '2025-08-16 16:26:40', '2025-08-16 16:26:40'),
(20, 'A5', 'C4', 3, 1, '2025-08-16 16:26:40', '2025-08-16 16:26:40'),
(21, 'A6', 'C1', 3, 1, '2025-08-16 16:26:54', '2025-08-16 16:26:54'),
(22, 'A6', 'C2', 2, 1, '2025-08-16 16:26:54', '2025-08-16 16:26:54'),
(23, 'A6', 'C3', 4, 1, '2025-08-16 16:26:54', '2025-08-16 16:26:54'),
(24, 'A6', 'C4', 4, 1, '2025-08-16 16:26:54', '2025-08-16 16:26:54'),
(25, 'A7', 'C1', 4, 1, '2025-08-16 16:27:07', '2025-08-16 16:27:07'),
(26, 'A7', 'C2', 3, 1, '2025-08-16 16:27:07', '2025-08-16 16:27:07'),
(27, 'A7', 'C3', 3, 1, '2025-08-16 16:27:07', '2025-08-16 16:27:07'),
(28, 'A7', 'C4', 3, 1, '2025-08-16 16:27:07', '2025-08-16 16:27:07'),
(29, 'A8', 'C1', 3, 1, '2025-08-16 16:27:21', '2025-08-16 16:27:21'),
(30, 'A8', 'C2', 3, 1, '2025-08-16 16:27:21', '2025-08-16 16:27:21'),
(31, 'A8', 'C3', 3, 1, '2025-08-16 16:27:21', '2025-08-16 16:27:21'),
(32, 'A8', 'C4', 3, 1, '2025-08-16 16:27:21', '2025-08-16 16:27:21');

-- --------------------------------------------------------

--
-- Struktur dari tabel `nilai_standar_saw`
--

CREATE TABLE `nilai_standar_saw` (
  `id_nilai` int(11) NOT NULL,
  `keterangan` varchar(20) NOT NULL,
  `singkatan` varchar(2) NOT NULL,
  `nilai` int(11) NOT NULL,
  `created_by` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `nilai_standar_saw`
--

INSERT INTO `nilai_standar_saw` (`id_nilai`, `keterangan`, `singkatan`, `nilai`, `created_by`, `created_at`, `updated_at`) VALUES
(1, 'Sangat Rendah', 'SR', 1, NULL, '2025-08-16 16:02:46', '2025-08-16 16:02:46'),
(2, 'Rendah', 'R', 2, NULL, '2025-08-16 16:02:46', '2025-08-16 16:02:46'),
(3, 'Cukup', 'C', 3, NULL, '2025-08-16 16:02:46', '2025-08-16 16:02:46'),
(4, 'Tinggi', 'T', 4, NULL, '2025-08-16 16:02:46', '2025-08-16 16:02:46'),
(5, 'Sangat Tinggi', 'ST', 5, NULL, '2025-08-16 16:02:46', '2025-08-16 16:02:46');

-- --------------------------------------------------------

--
-- Struktur dari tabel `produk`
--

CREATE TABLE `produk` (
  `id_produk` char(2) NOT NULL,
  `nama_produk` varchar(100) NOT NULL,
  `kategori_produk` enum('Individu','Kumpulan') NOT NULL,
  `deskripsi` text DEFAULT NULL,
  `created_by` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `produk`
--

INSERT INTO `produk` (`id_produk`, `nama_produk`, `kategori_produk`, `deskripsi`, `created_by`, `created_at`, `updated_at`) VALUES
('A1', 'Carrier Eiger 85 Kg', 'Individu', '', NULL, '2025-08-16 16:02:46', '2025-08-16 16:23:51'),
('A2', 'Carrier Arei 85 Kg', 'Individu', '', NULL, '2025-08-16 16:02:46', '2025-08-16 16:23:45'),
('A3', 'Carrier Consina 85 Kg', 'Individu', '', 1, '2025-08-16 16:24:10', '2025-08-16 16:24:19'),
('A4', 'Carrier Avtech 85Kg', 'Individu', '', 1, '2025-08-16 16:24:32', '2025-08-16 16:24:32'),
('A5', 'Carrier Eiger 100Kg', 'Individu', '', 1, '2025-08-16 16:24:49', '2025-08-16 16:24:49'),
('A6', 'Carrier Arei 100Kg', 'Individu', '', 1, '2025-08-16 16:25:01', '2025-08-16 16:25:01'),
('A7', 'Carrier Consina 100 Kg', 'Individu', '', 1, '2025-08-16 16:25:20', '2025-08-16 16:25:30'),
('A8', 'Carrier Avtech 100 Kg', 'Individu', '', 1, '2025-08-16 16:25:43', '2025-08-16 16:25:43');

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `role` enum('admin','user') NOT NULL DEFAULT 'user',
  `last_login` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id_user`, `username`, `password_hash`, `nama_lengkap`, `email`, `role`, `last_login`, `created_at`, `updated_at`) VALUES
(1, 'admin', 'admin123', 'Administrator Sistem', 'admin@sistem.com', 'admin', '2025-08-16 23:22:50', '2025-08-16 16:02:46', '2025-08-16 16:22:50'),
(2, 'user1', 'user123', 'User Biasa Satu', 'user1@example.com', 'user', NULL, '2025-08-16 16:02:46', '2025-08-16 16:02:46'),
(3, 'user2', 'user123', 'User Biasa Dua', 'user2@example.com', 'user', NULL, '2025-08-16 16:02:46', '2025-08-16 16:02:46');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `hasil_saw`
--
ALTER TABLE `hasil_saw`
  ADD PRIMARY KEY (`id_hasil`),
  ADD KEY `id_produk` (`id_produk`),
  ADD KEY `calculated_by` (`calculated_by`);

--
-- Indeks untuk tabel `kriteria`
--
ALTER TABLE `kriteria`
  ADD PRIMARY KEY (`id_kriteria`),
  ADD KEY `created_by` (`created_by`);

--
-- Indeks untuk tabel `nilai_produk`
--
ALTER TABLE `nilai_produk`
  ADD PRIMARY KEY (`id_nilai_produk`),
  ADD UNIQUE KEY `unique_produk_kriteria` (`id_produk`,`id_kriteria`),
  ADD KEY `id_kriteria` (`id_kriteria`),
  ADD KEY `id_nilai_standar` (`id_nilai_standar`),
  ADD KEY `created_by` (`created_by`);

--
-- Indeks untuk tabel `nilai_standar_saw`
--
ALTER TABLE `nilai_standar_saw`
  ADD PRIMARY KEY (`id_nilai`),
  ADD KEY `created_by` (`created_by`);

--
-- Indeks untuk tabel `produk`
--
ALTER TABLE `produk`
  ADD PRIMARY KEY (`id_produk`),
  ADD KEY `created_by` (`created_by`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `hasil_saw`
--
ALTER TABLE `hasil_saw`
  MODIFY `id_hasil` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT untuk tabel `nilai_produk`
--
ALTER TABLE `nilai_produk`
  MODIFY `id_nilai_produk` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT untuk tabel `nilai_standar_saw`
--
ALTER TABLE `nilai_standar_saw`
  MODIFY `id_nilai` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `hasil_saw`
--
ALTER TABLE `hasil_saw`
  ADD CONSTRAINT `hasil_saw_ibfk_1` FOREIGN KEY (`id_produk`) REFERENCES `produk` (`id_produk`),
  ADD CONSTRAINT `hasil_saw_ibfk_2` FOREIGN KEY (`calculated_by`) REFERENCES `users` (`id_user`);

--
-- Ketidakleluasaan untuk tabel `kriteria`
--
ALTER TABLE `kriteria`
  ADD CONSTRAINT `kriteria_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`id_user`);

--
-- Ketidakleluasaan untuk tabel `nilai_produk`
--
ALTER TABLE `nilai_produk`
  ADD CONSTRAINT `nilai_produk_ibfk_1` FOREIGN KEY (`id_produk`) REFERENCES `produk` (`id_produk`),
  ADD CONSTRAINT `nilai_produk_ibfk_2` FOREIGN KEY (`id_kriteria`) REFERENCES `kriteria` (`id_kriteria`),
  ADD CONSTRAINT `nilai_produk_ibfk_3` FOREIGN KEY (`id_nilai_standar`) REFERENCES `nilai_standar_saw` (`id_nilai`),
  ADD CONSTRAINT `nilai_produk_ibfk_4` FOREIGN KEY (`created_by`) REFERENCES `users` (`id_user`);

--
-- Ketidakleluasaan untuk tabel `nilai_standar_saw`
--
ALTER TABLE `nilai_standar_saw`
  ADD CONSTRAINT `nilai_standar_saw_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`id_user`);

--
-- Ketidakleluasaan untuk tabel `produk`
--
ALTER TABLE `produk`
  ADD CONSTRAINT `produk_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`id_user`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
