-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Oct 24, 2026 at 04:34 AM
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
-- Table structure for table `components`
--

CREATE TABLE `components` (
  `component_id` int(10) UNSIGNED NOT NULL,
  `model_id` int(10) UNSIGNED NOT NULL,
  `component` varchar(60) NOT NULL,
  `description` text DEFAULT NULL,
  `country_id` smallint(5) UNSIGNED DEFAULT NULL,
  `replaceable` tinyint(1) NOT NULL,
  `cost` decimal(10,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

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
  `name` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Stand-in structure for view `listing_scores`
-- (See below for the actual view)
--
CREATE TABLE `listing_scores` (
`listing_id` int(10) unsigned
,`repair_pts` decimal(6,1)
,`energy_pts` decimal(8,1)
,`support_pts` decimal(13,1)
,`battery_pts` decimal(3,0)
,`total_pts` decimal(17,0)
);

-- --------------------------------------------------------

--
-- Table structure for table `phone_listing`
--

CREATE TABLE `phone_listing` (
  `listing_id` int(10) UNSIGNED NOT NULL,
  `seller_id` int(10) UNSIGNED NOT NULL,
  `model_id` int(10) UNSIGNED NOT NULL,
  `grade_id` tinyint(3) UNSIGNED NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `colour` varchar(30) NOT NULL,
  `storage_gb` smallint(5) UNSIGNED NOT NULL,
  `imei` char(15) DEFAULT NULL,
  `battery_health_pct` tinyint(3) UNSIGNED NOT NULL,
  `imei_check_passed` tinyint(1) NOT NULL DEFAULT 0,
  `account_lock_removed` tinyint(1) NOT NULL DEFAULT 0,
  `factory_reset` tinyint(1) NOT NULL DEFAULT 0,
  `has_original_box` tinyint(1) NOT NULL DEFAULT 0,
  `has_charger` tinyint(1) NOT NULL DEFAULT 0,
  `plastic_free_packaging` tinyint(1) NOT NULL DEFAULT 0,
  `status` enum('draft','active','sold','withdrawn') NOT NULL DEFAULT 'draft',
  `notes` mediumtext DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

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
  `repairability_index` decimal(3,2) DEFAULT NULL COMMENT 'EU repairability index, 0-5',
  `energy_class` enum('A','B','C','D','E','F','G') DEFAULT NULL COMMENT 'EU energy efficiency class',
  `assembly_country` smallint(5) UNSIGNED DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `repair_information`
--

CREATE TABLE `repair_information` (
  `repair_id` int(10) UNSIGNED NOT NULL,
  `model_id` int(10) UNSIGNED NOT NULL,
  `duration` smallint(5) UNSIGNED NOT NULL,
  `repair_type` varchar(60) NOT NULL,
  `description` text NOT NULL,
  `cost` decimal(8,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(10) UNSIGNED NOT NULL,
  `email` varchar(255) NOT NULL,
  `display_name` varchar(60) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `account_type` enum('personal','business') NOT NULL DEFAULT 'personal',
  `is_admin` tinyint(1) NOT NULL DEFAULT 0,
  `joined_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Structure for view `listing_scores`
--
DROP TABLE IF EXISTS `listing_scores`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `listing_scores`  AS SELECT `f`.`listing_id` AS `listing_id`, `f`.`repair_pts` AS `repair_pts`, `f`.`energy_pts` AS `energy_pts`, `f`.`support_pts` AS `support_pts`, `f`.`battery_pts` AS `battery_pts`, round((coalesce(`f`.`repair_pts` * 30,0) + coalesce(`f`.`energy_pts` * 20,0) + coalesce(`f`.`support_pts` * 25,0) + `f`.`battery_pts` * 25) / (if(`f`.`repair_pts` is null,0,30) + if(`f`.`energy_pts` is null,0,20) + if(`f`.`support_pts` is null,0,25) + 25),0) AS `total_pts` FROM (select `l`.`listing_id` AS `listing_id`,round(least(`m`.`repairability_index`,5) / 5 * 100,1) AS `repair_pts`,if(`m`.`energy_class` is null,NULL,round((7 - field(`m`.`energy_class`,'A','B','C','D','E','F','G')) / 6 * 100,1)) AS `energy_pts`,round(least(greatest(to_days(`m`.`support_end_date`) - to_days(curdate()),0) / 365.25,5) / 5 * 100,1) AS `support_pts`,least(`l`.`battery_health_pct`,100) AS `battery_pts` from (`phone_listing` `l` join `phone_model` `m` on(`m`.`model_id` = `l`.`model_id`))) AS `f` ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `components`
--
ALTER TABLE `components`
  ADD PRIMARY KEY (`component_id`),
  ADD KEY `component` (`model_id`),
  ADD KEY `fk_components_country` (`country_id`);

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
-- Indexes for table `phone_listing`
--
ALTER TABLE `phone_listing`
  ADD PRIMARY KEY (`listing_id`),
  ADD UNIQUE KEY `uq_listing_imei` (`imei`),
  ADD KEY `idx_listing_model` (`model_id`),
  ADD KEY `idx_listing_grade` (`grade_id`),
  ADD KEY `idx_listing_browse` (`status`,`model_id`),
  ADD KEY `idx_listing_price` (`status`,`price`),
  ADD KEY `fk_listing_seller` (`seller_id`);

--
-- Indexes for table `phone_model`
--
ALTER TABLE `phone_model`
  ADD PRIMARY KEY (`model_id`),
  ADD UNIQUE KEY `uq_model_name` (`brand`,`model_name`),
  ADD KEY `assembly_country` (`assembly_country`);

--
-- Indexes for table `repair_information`
--
ALTER TABLE `repair_information`
  ADD PRIMARY KEY (`repair_id`),
  ADD KEY `idx_repair_model` (`model_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `components`
--
ALTER TABLE `components`
  MODIFY `component_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `countries`
--
ALTER TABLE `countries`
  MODIFY `country_id` smallint(5) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `phone_listing`
--
ALTER TABLE `phone_listing`
  MODIFY `listing_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `phone_model`
--
ALTER TABLE `phone_model`
  MODIFY `model_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `repair_information`
--
ALTER TABLE `repair_information`
  MODIFY `repair_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `components`
--
ALTER TABLE `components`
  ADD CONSTRAINT `components_ibfk_1` FOREIGN KEY (`model_id`) REFERENCES `phone_model` (`model_id`),
  ADD CONSTRAINT `fk_components_country` FOREIGN KEY (`country_id`) REFERENCES `countries` (`country_id`);

--
-- Constraints for table `phone_listing`
--
ALTER TABLE `phone_listing`
  ADD CONSTRAINT `fk_listing_seller` FOREIGN KEY (`seller_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `phone_listing_ibfk_1` FOREIGN KEY (`model_id`) REFERENCES `phone_model` (`model_id`),
  ADD CONSTRAINT `phone_listing_ibfk_2` FOREIGN KEY (`grade_id`) REFERENCES `condition_grades` (`grade_id`);

--
-- Constraints for table `phone_model`
--
ALTER TABLE `phone_model`
  ADD CONSTRAINT `phone_model_ibfk_1` FOREIGN KEY (`assembly_country`) REFERENCES `countries` (`country_id`);

--
-- Constraints for table `repair_information`
--
ALTER TABLE `repair_information`
  ADD CONSTRAINT `repair_information_ibfk_1` FOREIGN KEY (`model_id`) REFERENCES `phone_model` (`model_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
