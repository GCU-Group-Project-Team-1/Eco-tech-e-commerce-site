-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Oct 09, 2026 at 03:44 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `phone_data`
--

-- --------------------------------------------------------

--
-- Table structure for table `condition_grades`
--

CREATE TABLE `condition_grades` (
  `grade_id` tinyint(3) UNSIGNED NOT NULL,
  `name` varchar(30) NOT NULL,
  `points` decimal(4,1) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `countries`
--

CREATE TABLE `countries` (
  `country_id` smallint(5) UNSIGNED NOT NULL,
  `name` varchar(80) NOT NULL,
  `dist_to_uk` int(10) UNSIGNED NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `phone_model`
--

CREATE TABLE `phone_model` (
  `model_id` int(10) UNSIGNED NOT NULL,
  `brand` varchar(40) NOT NULL,
  `model_name` varchar(80) NOT NULL,
  `release_date` date NOT NULL,
  `support_end_date` date DEFAULT NULL,
  `repairable` decimal(3,1) DEFAULT NULL,
  `energy_consumption` decimal(3,1) DEFAULT NULL,
  `assembly_country` smallint(5) UNSIGNED NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `condition_grades`
--
ALTER TABLE `condition_grades`
  ADD PRIMARY KEY (`grade_id`);

--
-- Indexes for table `countries`
--
ALTER TABLE `countries`
  ADD PRIMARY KEY (`country_id`);

--
-- Indexes for table `phone_model`
--
ALTER TABLE `phone_model`
  ADD PRIMARY KEY (`model_id`),
  ADD KEY `assembly_country` (`assembly_country`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `countries`
--
ALTER TABLE `countries`
  MODIFY `country_id` smallint(5) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `phone_model`
--
ALTER TABLE `phone_model`
  MODIFY `model_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `phone_model`
--
ALTER TABLE `phone_model`
  ADD CONSTRAINT `phone_model_ibfk_1` FOREIGN KEY (`assembly_country`) REFERENCES `countries` (`country_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
