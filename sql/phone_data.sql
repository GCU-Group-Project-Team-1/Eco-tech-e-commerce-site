-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Oct 24, 2026 at 06:34 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET FOREIGN_KEY_CHECKS=0;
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

DROP TABLE IF EXISTS `components`;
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

DROP TABLE IF EXISTS `condition_grades`;
CREATE TABLE `condition_grades` (
  `grade_id` tinyint(3) UNSIGNED NOT NULL,
  `name` varchar(30) NOT NULL,
  `points` decimal(4,1) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `condition_grades`
--

INSERT INTO `condition_grades` (`grade_id`, `name`, `points`) VALUES
(1, 'Excellent', 100.0),
(2, 'Very good', 80.0),
(3, 'Good', 60.0),
(4, 'Fair', 40.0);

-- --------------------------------------------------------

--
-- Table structure for table `countries`
--

DROP TABLE IF EXISTS `countries`;
CREATE TABLE `countries` (
  `country_id` smallint(5) UNSIGNED NOT NULL,
  `name` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Stand-in structure for view `listing_scores`
-- (See below for the actual view)
--
DROP VIEW IF EXISTS `listing_scores`;
CREATE TABLE `listing_scores` (
`listing_id` int(10) unsigned
,`battery_pts` decimal(3,0)
,`condition_pts` decimal(9,1)
,`packaging_pts` int(3)
,`charger_pts` int(3)
,`total_pts` decimal(12,0)
);

-- --------------------------------------------------------

--
-- Table structure for table `phone_listing`
--

DROP TABLE IF EXISTS `phone_listing`;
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

DROP TABLE IF EXISTS `phone_model`;
CREATE TABLE `phone_model` (
  `model_id` int(10) UNSIGNED NOT NULL,
  `brand` varchar(40) NOT NULL,
  `model_name` varchar(80) NOT NULL,
  `release_date` date NOT NULL,
  `repairability_index` decimal(3,2) DEFAULT NULL COMMENT 'EU repairability index, 0-5',
  `energy_class` enum('A','B','C','D','E','F','G') DEFAULT NULL COMMENT 'EU energy efficiency class',
  `assembly_country` smallint(5) UNSIGNED DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `phone_model`
--

INSERT INTO `phone_model` (`model_id`, `brand`, `model_name`, `release_date`, `repairability_index`, `energy_class`, `assembly_country`) VALUES
(1, 'Apple', 'iPhone 1', '2007-06-29', NULL, NULL, NULL),
(2, 'Apple', 'iPhone 11', '2019-09-20', NULL, NULL, NULL),
(3, 'Apple', 'iPhone 11 Pro', '2019-09-20', NULL, NULL, NULL),
(4, 'Apple', 'iPhone 11 Pro Max', '2019-09-20', NULL, NULL, NULL),
(5, 'Apple', 'iPhone 12', '2020-10-23', NULL, NULL, NULL),
(6, 'Apple', 'iPhone 12 Pro', '2020-10-23', NULL, NULL, NULL),
(7, 'Apple', 'iPhone 12 Pro Max', '2020-11-13', NULL, NULL, NULL),
(8, 'Apple', 'iPhone 12 mini', '2020-11-13', NULL, NULL, NULL),
(9, 'Apple', 'iPhone 13', '2021-09-24', NULL, NULL, NULL),
(10, 'Apple', 'iPhone 13 Pro', '2021-09-24', NULL, NULL, NULL),
(11, 'Apple', 'iPhone 13 Pro Max', '2021-09-24', NULL, NULL, NULL),
(12, 'Apple', 'iPhone 13 mini', '2021-09-24', NULL, NULL, NULL),
(13, 'Apple', 'iPhone 14', '2022-09-16', NULL, NULL, NULL),
(14, 'Apple', 'iPhone 14 Plus', '2022-10-07', NULL, NULL, NULL),
(15, 'Apple', 'iPhone 14 Pro', '2022-09-16', NULL, NULL, NULL),
(16, 'Apple', 'iPhone 14 Pro Max', '2022-09-16', NULL, NULL, NULL),
(17, 'Apple', 'iPhone 15', '2023-09-22', NULL, NULL, NULL),
(18, 'Apple', 'iPhone 15 Plus', '2023-09-22', NULL, NULL, NULL),
(19, 'Apple', 'iPhone 15 Pro', '2023-09-22', NULL, NULL, NULL),
(20, 'Apple', 'iPhone 15 Pro Max', '2023-09-22', NULL, NULL, NULL),
(21, 'Apple', 'iPhone 16', '2024-09-20', NULL, NULL, NULL),
(22, 'Apple', 'iPhone 16 Plus', '2024-09-20', NULL, NULL, NULL),
(23, 'Apple', 'iPhone 16 Pro', '2024-09-20', NULL, NULL, NULL),
(24, 'Apple', 'iPhone 16 Pro Max', '2024-09-20', NULL, NULL, NULL),
(25, 'Apple', 'iPhone 16e', '2025-02-28', NULL, NULL, NULL),
(26, 'Apple', 'iPhone 17', '2025-09-19', NULL, NULL, NULL),
(27, 'Apple', 'iPhone 17 Air', '2025-09-19', NULL, NULL, NULL),
(28, 'Apple', 'iPhone 17 Pro', '2025-09-19', NULL, NULL, NULL),
(29, 'Apple', 'iPhone 17 Pro Max', '2025-09-19', NULL, NULL, NULL),
(30, 'Apple', 'iPhone 17e', '2026-03-11', NULL, NULL, NULL),
(31, 'Apple', 'iPhone 18 Pro', '2026-09-18', NULL, NULL, NULL),
(32, 'Apple', 'iPhone 18 Pro Max', '2026-09-18', NULL, NULL, NULL),
(33, 'Apple', 'iPhone 3G', '2008-07-11', NULL, NULL, NULL),
(34, 'Apple', 'iPhone 3GS', '2009-06-19', NULL, NULL, NULL),
(35, 'Apple', 'iPhone 4', '2010-06-24', NULL, NULL, NULL),
(36, 'Apple', 'iPhone 4S', '2011-10-14', NULL, NULL, NULL),
(37, 'Apple', 'iPhone 5', '2012-09-21', NULL, NULL, NULL),
(38, 'Apple', 'iPhone 5C', '2013-09-20', NULL, NULL, NULL),
(39, 'Apple', 'iPhone 5S', '2013-09-20', NULL, NULL, NULL),
(40, 'Apple', 'iPhone 6', '2014-09-25', NULL, NULL, NULL),
(41, 'Apple', 'iPhone 6 Plus', '2014-09-25', NULL, NULL, NULL),
(42, 'Apple', 'iPhone 6S', '2015-09-25', NULL, NULL, NULL),
(43, 'Apple', 'iPhone 6S Plus', '2015-09-25', NULL, NULL, NULL),
(44, 'Apple', 'iPhone 7', '2016-09-16', NULL, NULL, NULL),
(45, 'Apple', 'iPhone 7 Plus', '2016-09-16', NULL, NULL, NULL),
(46, 'Apple', 'iPhone 8', '2017-09-22', NULL, NULL, NULL),
(47, 'Apple', 'iPhone 8 Plus', '2017-09-22', NULL, NULL, NULL),
(48, 'Apple', 'iPhone SE (1st generation)', '2016-03-31', NULL, NULL, NULL),
(49, 'Apple', 'iPhone SE (2020)', '2020-04-24', NULL, NULL, NULL),
(50, 'Apple', 'iPhone SE (2022)', '2022-03-18', NULL, NULL, NULL),
(51, 'Apple', 'iPhone X', '2017-11-03', NULL, NULL, NULL),
(52, 'Apple', 'iPhone XR', '2018-10-26', NULL, NULL, NULL),
(53, 'Apple', 'iPhone XS', '2018-09-21', NULL, NULL, NULL),
(54, 'Apple', 'iPhone XS Max', '2018-09-21', NULL, NULL, NULL),
(55, 'Google', 'Pixel', '2016-10-20', NULL, NULL, NULL),
(56, 'Google', 'Pixel 10', '2025-08-28', NULL, NULL, NULL),
(57, 'Google', 'Pixel 10 Pro', '2025-08-28', NULL, NULL, NULL),
(58, 'Google', 'Pixel 10 Pro Fold', '2025-10-04', NULL, NULL, NULL),
(59, 'Google', 'Pixel 10 Pro XL', '2025-08-28', NULL, NULL, NULL),
(60, 'Google', 'Pixel 10a', '2026-03-05', NULL, NULL, NULL),
(61, 'Google', 'Pixel 11', '2026-08-20', NULL, NULL, NULL),
(62, 'Google', 'Pixel 11 Pro', '2026-08-20', NULL, NULL, NULL),
(63, 'Google', 'Pixel 11 Pro Fold', '2026-08-20', NULL, NULL, NULL),
(64, 'Google', 'Pixel 11 Pro XL', '2026-08-20', NULL, NULL, NULL),
(65, 'Google', 'Pixel 2', '2017-10-17', NULL, NULL, NULL),
(66, 'Google', 'Pixel 2 XL', '2017-10-17', NULL, NULL, NULL),
(67, 'Google', 'Pixel 3', '2018-10-18', NULL, NULL, NULL),
(68, 'Google', 'Pixel 3 XL', '2018-10-18', NULL, NULL, NULL),
(69, 'Google', 'Pixel 3a', '2019-05-15', NULL, NULL, NULL),
(70, 'Google', 'Pixel 3a XL', '2019-05-15', NULL, NULL, NULL),
(71, 'Google', 'Pixel 4', '2019-10-22', NULL, NULL, NULL),
(72, 'Google', 'Pixel 4 XL', '2019-10-22', NULL, NULL, NULL),
(73, 'Google', 'Pixel 4a (5G)', '2020-11-05', NULL, NULL, NULL),
(74, 'Google', 'Pixel 5', '2020-10-15', NULL, NULL, NULL),
(75, 'Google', 'Pixel 5a', '2021-08-26', NULL, NULL, NULL),
(76, 'Google', 'Pixel 6', '2021-10-28', NULL, NULL, NULL),
(77, 'Google', 'Pixel 6 Pro', '2021-10-28', NULL, NULL, NULL),
(78, 'Google', 'Pixel 6a', '2022-07-28', NULL, NULL, NULL),
(79, 'Google', 'Pixel 7', '2022-10-13', NULL, NULL, NULL),
(80, 'Google', 'Pixel 7 Pro', '2022-10-13', NULL, NULL, NULL),
(81, 'Google', 'Pixel 7a', '2023-05-10', NULL, NULL, NULL),
(82, 'Google', 'Pixel 8', '2023-10-12', NULL, NULL, NULL),
(83, 'Google', 'Pixel 8 Pro', '2023-10-12', NULL, NULL, NULL),
(84, 'Google', 'Pixel 8a', '2024-05-14', NULL, NULL, NULL),
(85, 'Google', 'Pixel 9', '2024-08-22', NULL, NULL, NULL),
(86, 'Google', 'Pixel 9 Pro', '2024-09-09', NULL, NULL, NULL),
(87, 'Google', 'Pixel 9 Pro Fold', '2024-09-04', NULL, NULL, NULL),
(88, 'Google', 'Pixel 9 Pro XL', '2024-08-22', NULL, NULL, NULL),
(89, 'Google', 'Pixel 9a', '2025-04-10', NULL, NULL, NULL),
(90, 'Google', 'Pixel Fold', '2023-06-27', NULL, NULL, NULL),
(91, 'Google', 'Pixel XL', '2016-10-20', NULL, NULL, NULL),
(92, 'Huawei', 'Mate 50 Pro', '2022-09-28', NULL, NULL, NULL),
(93, 'Huawei', 'Mate X3', '2023-04-08', NULL, NULL, NULL),
(94, 'Huawei', 'P30', '2019-03-26', NULL, NULL, NULL),
(95, 'Huawei', 'P50 Pro', '2021-08-12', NULL, NULL, NULL),
(96, 'Huawei', 'P60 Pro', '2023-03-31', NULL, NULL, NULL),
(97, 'Huawei', 'Pura 70', '2024-05-06', NULL, NULL, NULL),
(98, 'Huawei', 'Pura 70 Pro', '2024-04-29', NULL, NULL, NULL),
(99, 'Huawei', 'Pura 70 Ultra', '2024-04-29', NULL, NULL, NULL),
(100, 'Huawei', 'nova 11', '2023-04-27', NULL, NULL, NULL),
(101, 'Huawei', 'nova 11 Pro', '2023-04-27', NULL, NULL, NULL),
(102, 'Huawei', 'nova 12i', '2024-04-16', NULL, NULL, NULL),
(103, 'Huawei', 'nova 8i', '2021-07-22', NULL, NULL, NULL),
(104, 'Huawei', 'nova 9', '2021-09-30', NULL, NULL, NULL),
(105, 'Huawei', 'nova 9 SE', '2022-03-20', NULL, NULL, NULL),
(106, 'Huawei', 'nova Y70 Plus', '2022-05-01', NULL, NULL, NULL),
(107, 'Huawei', 'nova Y90', '2022-07-27', NULL, NULL, NULL),
(108, 'Motorola', 'Edge (2021)', '2021-08-01', NULL, NULL, NULL),
(109, 'Motorola', 'Edge (2022)', '2022-09-22', NULL, NULL, NULL),
(110, 'Motorola', 'Edge (2023)', '2023-09-01', NULL, NULL, NULL),
(111, 'Motorola', 'Edge 20', '2021-08-16', NULL, NULL, NULL),
(112, 'Motorola', 'Edge 20 Fusion', '2021-08-01', NULL, NULL, NULL),
(113, 'Motorola', 'Edge 20 Lite', '2021-08-01', NULL, NULL, NULL),
(114, 'Motorola', 'Edge 20 Pro', '2021-08-16', NULL, NULL, NULL),
(115, 'Motorola', 'Edge 30', '2022-05-12', NULL, NULL, NULL),
(116, 'Motorola', 'Edge 30 Fusion', '2022-09-08', NULL, NULL, NULL),
(117, 'Motorola', 'Edge 30 Neo', '2022-10-07', NULL, NULL, NULL),
(118, 'Motorola', 'Edge 30 Pro', '2022-03-04', NULL, NULL, NULL),
(119, 'Motorola', 'Edge 30 Ultra', '2022-09-08', NULL, NULL, NULL),
(120, 'Motorola', 'Edge 40', '2023-05-04', NULL, NULL, NULL),
(121, 'Motorola', 'Edge 40 Neo', '2023-09-14', NULL, NULL, NULL),
(122, 'Motorola', 'Edge 40 Pro', '2023-04-04', NULL, NULL, NULL),
(123, 'Motorola', 'Edge 50', '2024-07-01', NULL, NULL, NULL),
(124, 'Motorola', 'Edge 50 Fusion', '2024-05-15', NULL, NULL, NULL),
(125, 'Motorola', 'Edge 50 Neo', '2024-08-29', NULL, NULL, NULL),
(126, 'Motorola', 'Edge 50 Pro', '2024-04-08', NULL, NULL, NULL),
(127, 'Motorola', 'Edge 50 Ultra', '2024-05-15', NULL, NULL, NULL),
(128, 'Motorola', 'Edge 60', '2025-03-01', NULL, NULL, NULL),
(129, 'Motorola', 'Edge 60 Fusion', '2025-03-01', NULL, NULL, NULL),
(130, 'Motorola', 'Edge 60 Pro', '2025-04-01', NULL, NULL, NULL),
(131, 'Motorola', 'Edge 60 Stylus', '2025-03-01', NULL, NULL, NULL),
(132, 'Motorola', 'Edge 60s Pro', '2025-04-01', NULL, NULL, NULL),
(133, 'Motorola', 'Edge+ (2022)', '2022-02-01', NULL, NULL, NULL),
(134, 'Motorola', 'Edge+ (2023)', '2023-05-01', NULL, NULL, NULL),
(135, 'Motorola', 'Moto E13', '2023-02-13', NULL, NULL, NULL),
(136, 'Motorola', 'Moto E14', '2024-04-01', NULL, NULL, NULL),
(137, 'Motorola', 'Moto E15', '2024-12-01', NULL, NULL, NULL),
(138, 'Motorola', 'Moto E20', '2021-09-01', NULL, NULL, NULL),
(139, 'Motorola', 'Moto E22', '2022-10-11', NULL, NULL, NULL),
(140, 'Motorola', 'Moto E22I', '2022-10-01', NULL, NULL, NULL),
(141, 'Motorola', 'Moto E22S', '2022-10-01', NULL, NULL, NULL),
(142, 'Motorola', 'Moto E30', '2021-09-01', NULL, NULL, NULL),
(143, 'Motorola', 'Moto E32', '2022-05-01', NULL, NULL, NULL),
(144, 'Motorola', 'Moto E32S', '2022-06-01', NULL, NULL, NULL),
(145, 'Motorola', 'Moto E40', '2021-09-01', NULL, NULL, NULL),
(146, 'Motorola', 'Moto G (2022)', '2022-05-19', NULL, NULL, NULL),
(147, 'Motorola', 'Moto G (2023)', '2023-05-25', NULL, NULL, NULL),
(148, 'Motorola', 'Moto G (2025)', '2024-12-01', NULL, NULL, NULL),
(149, 'Motorola', 'Moto G (2026)', '2025-12-01', NULL, NULL, NULL),
(150, 'Motorola', 'Moto G 5G', '2020-12-07', NULL, NULL, NULL),
(151, 'Motorola', 'Moto G 5G (2024)', '2024-03-01', NULL, NULL, NULL),
(152, 'Motorola', 'Moto G Max', '2026-04-01', NULL, NULL, NULL),
(153, 'Motorola', 'Moto G Play (2023)', '2023-01-01', NULL, NULL, NULL),
(154, 'Motorola', 'Moto G Play (2024)', '2024-01-01', NULL, NULL, NULL),
(155, 'Motorola', 'Moto G Play (2026)', '2025-11-01', NULL, NULL, NULL),
(156, 'Motorola', 'Moto G Power (2021)', '2021-01-14', NULL, NULL, NULL),
(157, 'Motorola', 'Moto G Power (2022)', '2022-02-22', NULL, NULL, NULL),
(158, 'Motorola', 'Moto G Power (2026)', '2026-01-01', NULL, NULL, NULL),
(159, 'Motorola', 'Moto G Power 5G (2023)', '2023-04-01', NULL, NULL, NULL),
(160, 'Motorola', 'Moto G Power 5G (2024)', '2024-03-01', NULL, NULL, NULL),
(161, 'Motorola', 'Moto G Power 5G (2025)', '2025-01-01', NULL, NULL, NULL),
(162, 'Motorola', 'Moto G Pure', '2021-09-01', NULL, NULL, NULL),
(163, 'Motorola', 'Moto G Pure (2021)', '2021-11-01', NULL, NULL, NULL),
(164, 'Motorola', 'Moto G Stylus (2026)', '2026-04-01', NULL, NULL, NULL),
(165, 'Motorola', 'Moto G Stylus 5G', '2021-06-14', NULL, NULL, NULL),
(166, 'Motorola', 'Moto G Stylus 5G (2022)', '2022-04-27', NULL, NULL, NULL),
(167, 'Motorola', 'Moto G Stylus 5G (2023)', '2023-06-02', NULL, NULL, NULL),
(168, 'Motorola', 'Moto G Stylus 5G (2024)', '2024-05-30', NULL, NULL, NULL),
(169, 'Motorola', 'Moto G Stylus 5G (2025)', '2025-03-01', NULL, NULL, NULL),
(170, 'Motorola', 'Moto G04', '2024-01-01', NULL, NULL, NULL),
(171, 'Motorola', 'Moto G04s', '2024-04-29', NULL, NULL, NULL),
(172, 'Motorola', 'Moto G05', '2024-12-01', NULL, NULL, NULL),
(173, 'Motorola', 'Moto G13', '2023-01-24', NULL, NULL, NULL),
(174, 'Motorola', 'Moto G14', '2023-08-08', NULL, NULL, NULL),
(175, 'Motorola', 'Moto G15', '2024-12-01', NULL, NULL, NULL),
(176, 'Motorola', 'Moto G15 Power', '2024-12-01', NULL, NULL, NULL),
(177, 'Motorola', 'Moto G17', '2026-01-01', NULL, NULL, NULL),
(178, 'Motorola', 'Moto G17 Power', '2026-01-01', NULL, NULL, NULL),
(179, 'Motorola', 'Moto G200 5G', '2021-11-01', NULL, NULL, NULL),
(180, 'Motorola', 'Moto G22', '2022-03-04', NULL, NULL, NULL),
(181, 'Motorola', 'Moto G23', '2023-01-24', NULL, NULL, NULL),
(182, 'Motorola', 'Moto G24', '2024-02-06', NULL, NULL, NULL),
(183, 'Motorola', 'Moto G24 Power', '2024-02-07', NULL, NULL, NULL),
(184, 'Motorola', 'Moto G30', '2021-03-17', NULL, NULL, NULL),
(185, 'Motorola', 'Moto G31', '2021-12-06', NULL, NULL, NULL),
(186, 'Motorola', 'Moto G32', '2022-08-16', NULL, NULL, NULL),
(187, 'Motorola', 'Moto G34', '2023-12-29', NULL, NULL, NULL),
(188, 'Motorola', 'Moto G35', '2024-09-25', NULL, NULL, NULL),
(189, 'Motorola', 'Moto G37', '2026-04-01', NULL, NULL, NULL),
(190, 'Motorola', 'Moto G37 Power', '2026-04-01', NULL, NULL, NULL),
(191, 'Motorola', 'Moto G41', '2021-11-01', NULL, NULL, NULL),
(192, 'Motorola', 'Moto G42', '2022-06-28', NULL, NULL, NULL),
(193, 'Motorola', 'Moto G45 5G', '2024-09-01', NULL, NULL, NULL),
(194, 'Motorola', 'Moto G47', '2026-04-01', NULL, NULL, NULL),
(195, 'Motorola', 'Moto G51 5G', '2021-12-16', NULL, NULL, NULL),
(196, 'Motorola', 'Moto G52', '2022-04-20', NULL, NULL, NULL),
(197, 'Motorola', 'Moto G52J 5G', '2022-06-01', NULL, NULL, NULL),
(198, 'Motorola', 'Moto G53', '2022-12-15', NULL, NULL, NULL),
(199, 'Motorola', 'Moto G53J 5G', '2023-06-01', NULL, NULL, NULL),
(200, 'Motorola', 'Moto G53Y 5G', '2023-06-01', NULL, NULL, NULL),
(201, 'Motorola', 'Moto G53s 5G', '2023-06-01', NULL, NULL, NULL),
(202, 'Motorola', 'Moto G54', '2023-09-05', NULL, NULL, NULL),
(203, 'Motorola', 'Moto G55', '2024-09-06', NULL, NULL, NULL),
(204, 'Motorola', 'Moto G56 5G', '2025-05-01', NULL, NULL, NULL),
(205, 'Motorola', 'Moto G57', '2025-11-01', NULL, NULL, NULL),
(206, 'Motorola', 'Moto G57 Power', '2025-11-01', NULL, NULL, NULL),
(207, 'Motorola', 'Moto G62 5G', '2022-06-01', NULL, NULL, NULL),
(208, 'Motorola', 'Moto G64 5G', '2024-04-01', NULL, NULL, NULL),
(209, 'Motorola', 'Moto G64Y 5G', '2024-04-01', NULL, NULL, NULL),
(210, 'Motorola', 'Moto G66 5G', '2025-05-01', NULL, NULL, NULL),
(211, 'Motorola', 'Moto G67', '2026-01-01', NULL, NULL, NULL),
(212, 'Motorola', 'Moto G71 5G', '2022-01-19', NULL, NULL, NULL),
(213, 'Motorola', 'Moto G72', '2022-10-03', NULL, NULL, NULL),
(214, 'Motorola', 'Moto G73', '2023-01-24', NULL, NULL, NULL),
(215, 'Motorola', 'Moto G75 5G', '2024-10-01', NULL, NULL, NULL),
(216, 'Motorola', 'Moto G77', '2026-01-01', NULL, NULL, NULL),
(217, 'Motorola', 'Moto G77 power', '2026-04-01', NULL, NULL, NULL),
(218, 'Motorola', 'Moto G82', '2022-06-07', NULL, NULL, NULL),
(219, 'Motorola', 'Moto G84 5G', '2023-08-01', NULL, NULL, NULL),
(220, 'Motorola', 'Moto G85', '2024-06-25', NULL, NULL, NULL),
(221, 'Motorola', 'Moto G86 5G', '2025-06-01', NULL, NULL, NULL),
(222, 'Motorola', 'Moto G86 Power 5G', '2025-06-01', NULL, NULL, NULL),
(223, 'Motorola', 'Moto G87', '2026-04-01', NULL, NULL, NULL),
(224, 'Motorola', 'Moto G96 5G', '2025-06-01', NULL, NULL, NULL),
(225, 'Motorola', 'Moto g06', '2025-08-01', NULL, NULL, NULL),
(226, 'Motorola', 'Moto g06 power', '2025-08-01', NULL, NULL, NULL),
(227, 'Motorola', 'One 5G Ace', '2021-01-14', NULL, NULL, NULL),
(228, 'Motorola', 'Razr (2022)', '2022-10-01', NULL, NULL, NULL),
(229, 'Motorola', 'Razr (2023)', '2023-09-01', NULL, NULL, NULL),
(230, 'Motorola', 'Razr 2024', '2024-06-01', NULL, NULL, NULL),
(231, 'Motorola', 'Razr 2025', '2025-03-01', NULL, NULL, NULL),
(232, 'Motorola', 'Razr 40', '2023-06-21', NULL, NULL, NULL),
(233, 'Motorola', 'Razr 40 Ultra', '2023-06-05', NULL, NULL, NULL),
(234, 'Motorola', 'Razr 40S', '2023-11-01', NULL, NULL, NULL),
(235, 'Motorola', 'Razr 50', '2024-06-25', NULL, NULL, NULL),
(236, 'Motorola', 'Razr 50 Ultra', '2024-06-25', NULL, NULL, NULL),
(237, 'Motorola', 'Razr 50d', '2024-06-01', NULL, NULL, NULL),
(238, 'Motorola', 'Razr 50s', '2024-06-01', NULL, NULL, NULL),
(239, 'Motorola', 'Razr 60', '2025-03-01', NULL, NULL, NULL),
(240, 'Motorola', 'Razr 60 Ultra', '2025-02-01', NULL, NULL, NULL),
(241, 'Motorola', 'Razr 60d', '2025-03-01', NULL, NULL, NULL),
(242, 'Motorola', 'Razr 60s', '2025-03-01', NULL, NULL, NULL),
(243, 'Motorola', 'Razr Ultra 2025', '2025-02-01', NULL, NULL, NULL),
(244, 'Motorola', 'Razr+ (2023)', '2023-06-01', NULL, NULL, NULL),
(245, 'Motorola', 'Razr+ 2024', '2024-06-01', NULL, NULL, NULL),
(246, 'Motorola', 'Razr+ 2025', '2025-03-01', NULL, NULL, NULL),
(247, 'Motorola', 'Signature', '2026-01-01', NULL, NULL, NULL),
(248, 'Motorola', 'ThinkPhone', '2023-01-29', NULL, NULL, NULL),
(249, 'Motorola', 'ThinkPhone 25 by motorola', '2024-08-01', NULL, NULL, NULL),
(250, 'Motorola', 'ThinkPhone by Motorola', '2023-01-01', NULL, NULL, NULL),
(251, 'Motorola', 'edge 2024', '2024-05-01', NULL, NULL, NULL),
(252, 'Motorola', 'edge 2025', '2025-06-01', NULL, NULL, NULL),
(253, 'Motorola', 'edge 2026', '2026-06-01', NULL, NULL, NULL),
(254, 'Motorola', 'edge 60 neo', '2025-09-01', NULL, NULL, NULL),
(255, 'Motorola', 'edge 70', '2025-10-01', NULL, NULL, NULL),
(256, 'Motorola', 'edge 70 Max', '2026-06-01', NULL, NULL, NULL),
(257, 'Motorola', 'edge 70 Pro', '2026-04-01', NULL, NULL, NULL),
(258, 'Motorola', 'edge 70 Pro+', '2026-04-01', NULL, NULL, NULL),
(259, 'Motorola', 'edge 70 fusion', '2026-02-01', NULL, NULL, NULL),
(260, 'Motorola', 'edge 70 fusion+', '2026-02-01', NULL, NULL, NULL),
(261, 'Motorola', 'moto g67 power 5G', '2025-09-01', NULL, NULL, NULL),
(262, 'Motorola', 'razr 2026', '2026-03-01', NULL, NULL, NULL),
(263, 'Motorola', 'razr 70', '2026-03-01', NULL, NULL, NULL),
(264, 'Motorola', 'razr 70 Plus', '2026-05-01', NULL, NULL, NULL),
(265, 'Motorola', 'razr 70 Ultra', '2026-03-01', NULL, NULL, NULL),
(266, 'Motorola', 'razr Fold', '2026-03-01', NULL, NULL, NULL),
(267, 'Motorola', 'razr Fold 2026', '2026-03-01', NULL, NULL, NULL),
(268, 'Motorola', 'razr Ultra 2026', '2026-03-01', NULL, NULL, NULL),
(269, 'Motorola', 'razr+ 2026', '2026-05-01', NULL, NULL, NULL),
(270, 'Nokia', '1', '2018-04-01', NULL, NULL, NULL),
(271, 'Nokia', '1 Plus', '2019-02-24', NULL, NULL, NULL),
(272, 'Nokia', '1.3', '2020-04-02', NULL, NULL, NULL),
(273, 'Nokia', '1.4', '2021-02-03', NULL, NULL, NULL),
(274, 'Nokia', '2', '2017-11-01', NULL, NULL, NULL),
(275, 'Nokia', '2.1', '2018-08-01', NULL, NULL, NULL),
(276, 'Nokia', '2.2', '2019-06-11', NULL, NULL, NULL),
(277, 'Nokia', '2.3', '2019-12-19', NULL, NULL, NULL),
(278, 'Nokia', '2.4', '2020-09-30', NULL, NULL, NULL),
(279, 'Nokia', '3', '2017-06-17', NULL, NULL, NULL),
(280, 'Nokia', '3.1', '2018-05-01', NULL, NULL, NULL),
(281, 'Nokia', '3.1 Plus', '2018-04-01', NULL, NULL, NULL),
(282, 'Nokia', '3.2', '2019-05-22', NULL, NULL, NULL),
(283, 'Nokia', '3.4', '2020-10-26', NULL, NULL, NULL),
(284, 'Nokia', '4.2', '2019-05-07', NULL, NULL, NULL),
(285, 'Nokia', '5', '2017-07-17', NULL, NULL, NULL),
(286, 'Nokia', '5.1', '2018-08-01', NULL, NULL, NULL),
(287, 'Nokia', '5.1 Plus', '2018-12-05', NULL, NULL, NULL),
(288, 'Nokia', '5.3', '2020-04-02', NULL, NULL, NULL),
(289, 'Nokia', '5.4', '2020-12-25', NULL, NULL, NULL),
(290, 'Nokia', '6', '2017-01-19', NULL, NULL, NULL),
(291, 'Nokia', '6.1', '2018-05-06', NULL, NULL, NULL),
(292, 'Nokia', '6.1 Plus', '2018-08-21', NULL, NULL, NULL),
(293, 'Nokia', '6.2', '2019-10-17', NULL, NULL, NULL),
(294, 'Nokia', '7 Plus', '2018-04-30', NULL, NULL, NULL),
(295, 'Nokia', '7.1', '2018-10-28', NULL, NULL, NULL),
(296, 'Nokia', '7.2', '2019-09-23', NULL, NULL, NULL),
(297, 'Nokia', '8', '2017-09-07', NULL, NULL, NULL),
(298, 'Nokia', '8 Sirocco', '2018-04-23', NULL, NULL, NULL),
(299, 'Nokia', '8.1', '2018-12-05', NULL, NULL, NULL),
(300, 'Nokia', '8.3 5G', '2020-09-15', NULL, NULL, NULL),
(301, 'Nokia', '9 Pureview', '2019-03-13', NULL, NULL, NULL),
(302, 'Nokia', 'C01 Plus', '2021-06-28', NULL, NULL, NULL),
(303, 'Nokia', 'C1', '2019-12-11', NULL, NULL, NULL),
(304, 'Nokia', 'C1 2nd Edition', '2021-08-27', NULL, NULL, NULL),
(305, 'Nokia', 'C1 Plus', '2021-01-29', NULL, NULL, NULL),
(306, 'Nokia', 'C10', '2021-06-29', NULL, NULL, NULL),
(307, 'Nokia', 'C110', '2023-06-14', NULL, NULL, NULL),
(308, 'Nokia', 'C2', '2020-03-22', NULL, NULL, NULL),
(309, 'Nokia', 'C2 2nd Edition', '2022-04-19', NULL, NULL, NULL),
(310, 'Nokia', 'C20', '2021-06-06', NULL, NULL, NULL),
(311, 'Nokia', 'C20 Plus', '2021-06-16', NULL, NULL, NULL),
(312, 'Nokia', 'C21', '2022-05-03', NULL, NULL, NULL),
(313, 'Nokia', 'C21 Plus', '2022-04-29', NULL, NULL, NULL),
(314, 'Nokia', 'C210', '2023-09-14', NULL, NULL, NULL),
(315, 'Nokia', 'C22', '2023-02-25', NULL, NULL, NULL),
(316, 'Nokia', 'C3', '2020-08-13', NULL, NULL, NULL),
(317, 'Nokia', 'C30', '2021-10-12', NULL, NULL, NULL),
(318, 'Nokia', 'C300', '2023-06-14', NULL, NULL, NULL),
(319, 'Nokia', 'C31', '2022-09-01', NULL, NULL, NULL),
(320, 'Nokia', 'C32', '2023-02-25', NULL, NULL, NULL),
(321, 'Nokia', 'G10', '2021-04-26', NULL, NULL, NULL),
(322, 'Nokia', 'G100', '2022-10-01', NULL, NULL, NULL),
(323, 'Nokia', 'G11', '2022-03-24', NULL, NULL, NULL),
(324, 'Nokia', 'G20', '2021-05-17', NULL, NULL, NULL),
(325, 'Nokia', 'G21', '2022-02-15', NULL, NULL, NULL),
(326, 'Nokia', 'G22', '2023-02-25', NULL, NULL, NULL),
(327, 'Nokia', 'G310 5G', '2023-08-24', NULL, NULL, NULL),
(328, 'Nokia', 'G42', '2023-06-28', NULL, NULL, NULL),
(329, 'Nokia', 'G50', '2021-10-13', NULL, NULL, NULL),
(330, 'Nokia', 'G60', '2022-09-01', NULL, NULL, NULL),
(331, 'Nokia', 'T20', '2021-11-02', NULL, NULL, NULL),
(332, 'Nokia', 'T21', '2022-09-01', NULL, NULL, NULL),
(333, 'Nokia', 'X10', '2021-06-07', NULL, NULL, NULL),
(334, 'Nokia', 'X20', '2021-05-12', NULL, NULL, NULL),
(335, 'Nokia', 'X30', '2022-09-21', NULL, NULL, NULL),
(336, 'Nokia', 'X71', '2019-04-17', NULL, NULL, NULL),
(337, 'Nokia', 'XR20', '2021-08-04', NULL, NULL, NULL),
(338, 'Nokia', 'XR21', '2023-05-24', NULL, NULL, NULL),
(339, 'OnePlus', '10 Pro', '2022-01-13', NULL, NULL, NULL),
(340, 'OnePlus', '10T', '2022-08-06', NULL, NULL, NULL),
(341, 'OnePlus', '11', '2023-01-09', NULL, NULL, NULL),
(342, 'OnePlus', '11R', '2023-02-07', NULL, NULL, NULL),
(343, 'OnePlus', '12', '2023-12-11', NULL, NULL, NULL),
(344, 'OnePlus', '12R', '2024-02-06', NULL, NULL, NULL),
(345, 'OnePlus', '13', '2024-10-31', NULL, NULL, NULL),
(346, 'OnePlus', '13R', '2025-01-07', NULL, NULL, NULL),
(347, 'OnePlus', '13T', '2025-04-24', NULL, NULL, NULL),
(348, 'OnePlus', '15', '2025-11-13', NULL, NULL, NULL),
(349, 'OnePlus', '15R', '2025-12-22', NULL, NULL, NULL),
(350, 'OnePlus', '7T', '2019-09-27', NULL, NULL, NULL),
(351, 'OnePlus', '8', '2020-04-21', NULL, NULL, NULL),
(352, 'OnePlus', '8 Pro', '2020-04-21', NULL, NULL, NULL),
(353, 'OnePlus', '8T', '2020-10-16', NULL, NULL, NULL),
(354, 'OnePlus', '9', '2021-03-26', NULL, NULL, NULL),
(355, 'OnePlus', '9 Pro', '2021-03-30', NULL, NULL, NULL),
(356, 'OnePlus', '9R', '2021-04-14', NULL, NULL, NULL),
(357, 'OnePlus', '9RT 5G', '2021-10-19', NULL, NULL, NULL),
(358, 'OnePlus', 'Nord', '2020-08-04', NULL, NULL, NULL),
(359, 'OnePlus', 'Nord 2 5G', '2021-07-28', NULL, NULL, NULL),
(360, 'OnePlus', 'Nord 2T', '2022-05-21', NULL, NULL, NULL),
(361, 'OnePlus', 'Nord 3', '2023-07-11', NULL, NULL, NULL),
(362, 'OnePlus', 'Nord 4', '2024-08-08', NULL, NULL, NULL),
(363, 'OnePlus', 'Nord CE 2 5G', '2022-02-22', NULL, NULL, NULL),
(364, 'OnePlus', 'Nord CE 2 Lite 5G', '2022-04-30', NULL, NULL, NULL),
(365, 'OnePlus', 'Nord CE 3 Lite', '2023-04-11', NULL, NULL, NULL),
(366, 'OnePlus', 'Nord CE 5G', '2021-06-11', NULL, NULL, NULL),
(367, 'OnePlus', 'Nord N20 SE', '2022-08-08', NULL, NULL, NULL),
(368, 'Oppo', 'A15', '2020-10-27', NULL, NULL, NULL),
(369, 'Oppo', 'A16', '2021-07-17', NULL, NULL, NULL),
(370, 'Oppo', 'A53', '2020-08-25', NULL, NULL, NULL),
(371, 'Oppo', 'A54 5G', '2021-04-14', NULL, NULL, NULL),
(372, 'Oppo', 'A54s', '2021-11-18', NULL, NULL, NULL),
(373, 'Oppo', 'A55', '2021-10-01', NULL, NULL, NULL),
(374, 'Oppo', 'A57 4G', '2022-06-06', NULL, NULL, NULL),
(375, 'Oppo', 'A77', '2022-06-10', NULL, NULL, NULL),
(376, 'Oppo', 'A96', '2022-03-16', NULL, NULL, NULL),
(377, 'Oppo', 'Find N2 Flip', '2022-12-23', NULL, NULL, NULL),
(378, 'Oppo', 'Find N3 Flip', '2023-09-08', NULL, NULL, NULL),
(379, 'Oppo', 'Find X3 Neo', '2021-03-19', NULL, NULL, NULL),
(380, 'Oppo', 'Find X3 Pro', '2021-03-19', NULL, NULL, NULL),
(381, 'Oppo', 'Find X5', '2022-03-14', NULL, NULL, NULL),
(382, 'Oppo', 'Find X5 Pro', '2022-03-14', NULL, NULL, NULL),
(383, 'Oppo', 'Reno10', '2023-07-15', NULL, NULL, NULL),
(384, 'Oppo', 'Reno11', '2024-01-25', NULL, NULL, NULL),
(385, 'Oppo', 'Reno12', '2024-06-25', NULL, NULL, NULL),
(386, 'Oppo', 'Reno12 Pro', '2024-06-18', NULL, NULL, NULL),
(387, 'Oppo', 'Reno5 5G', '2021-01-07', NULL, NULL, NULL),
(388, 'Oppo', 'Reno6 5G', '2021-06-11', NULL, NULL, NULL),
(389, 'Oppo', 'Reno7', '2022-04-02', NULL, NULL, NULL),
(390, 'Oppo', 'Reno8', '2022-07-25', NULL, NULL, NULL),
(391, 'Oppo', 'Reno8 Pro', '2022-07-19', NULL, NULL, NULL),
(392, 'Oppo', 'Reno8 T', '2023-02-02', NULL, NULL, NULL),
(393, 'Samsung', 'ATIV SE', '2014-04-01', NULL, NULL, NULL),
(394, 'Samsung', 'G3812B Galaxy S3 Slim', '2014-03-01', NULL, NULL, NULL),
(395, 'Samsung', 'Galaxy A Quantum', '2020-05-22', NULL, NULL, NULL),
(396, 'Samsung', 'Galaxy A Quantum2', '2021-04-23', NULL, NULL, NULL),
(397, 'Samsung', 'Galaxy A01', '2019-12-18', NULL, NULL, NULL),
(398, 'Samsung', 'Galaxy A01 Core', '2020-08-06', NULL, NULL, NULL),
(399, 'Samsung', 'Galaxy A02', '2021-01-27', NULL, NULL, NULL),
(400, 'Samsung', 'Galaxy A02s', '2021-01-04', NULL, NULL, NULL),
(401, 'Samsung', 'Galaxy A03', '2022-01-21', NULL, NULL, NULL),
(402, 'Samsung', 'Galaxy A03 core', '2021-12-06', NULL, NULL, NULL),
(403, 'Samsung', 'Galaxy A03s', '2021-08-18', NULL, NULL, NULL),
(404, 'Samsung', 'Galaxy A04', '2022-10-10', NULL, NULL, NULL),
(405, 'Samsung', 'Galaxy A04e', '2022-11-07', NULL, NULL, NULL),
(406, 'Samsung', 'Galaxy A04s', '2022-09-22', NULL, NULL, NULL),
(407, 'Samsung', 'Galaxy A05', '2023-10-15', NULL, NULL, NULL),
(408, 'Samsung', 'Galaxy A05s', '2023-10-18', NULL, NULL, NULL),
(409, 'Samsung', 'Galaxy A06', '2024-08-22', NULL, NULL, NULL),
(410, 'Samsung', 'Galaxy A07 5G', '2026-01-30', NULL, NULL, NULL),
(411, 'Samsung', 'Galaxy A10', '2019-03-19', NULL, NULL, NULL),
(412, 'Samsung', 'Galaxy A10e', '2019-08-27', NULL, NULL, NULL),
(413, 'Samsung', 'Galaxy A10s', '2019-08-27', NULL, NULL, NULL),
(414, 'Samsung', 'Galaxy A11', '2020-05-15', NULL, NULL, NULL),
(415, 'Samsung', 'Galaxy A12', '2020-12-21', NULL, NULL, NULL),
(416, 'Samsung', 'Galaxy A12 (India)', '2021-08-12', NULL, NULL, NULL),
(417, 'Samsung', 'Galaxy A12 Nacho', '2021-08-09', NULL, NULL, NULL),
(418, 'Samsung', 'Galaxy A13', '2022-03-23', NULL, NULL, NULL),
(419, 'Samsung', 'Galaxy A13 (SM-A137)', '2022-07-01', NULL, NULL, NULL),
(420, 'Samsung', 'Galaxy A14', '2023-03-27', NULL, NULL, NULL),
(421, 'Samsung', 'Galaxy A15 5G', '2023-12-16', NULL, NULL, NULL),
(422, 'Samsung', 'Galaxy A16', '2024-11-20', NULL, NULL, NULL),
(423, 'Samsung', 'Galaxy A17 5G', '2025-08-27', NULL, NULL, NULL),
(424, 'Samsung', 'Galaxy A2 Core', '2019-04-01', NULL, NULL, NULL),
(425, 'Samsung', 'Galaxy A20', '2019-04-05', NULL, NULL, NULL),
(426, 'Samsung', 'Galaxy A20e', '2019-05-01', NULL, NULL, NULL),
(427, 'Samsung', 'Galaxy A20s', '2019-10-05', NULL, NULL, NULL),
(428, 'Samsung', 'Galaxy A21', '2020-06-26', NULL, NULL, NULL),
(429, 'Samsung', 'Galaxy A21s', '2020-06-02', NULL, NULL, NULL),
(430, 'Samsung', 'Galaxy A22', '2021-07-01', NULL, NULL, NULL),
(431, 'Samsung', 'Galaxy A23 5G', '2022-09-02', NULL, NULL, NULL),
(432, 'Samsung', 'Galaxy A24 4G', '2023-05-05', NULL, NULL, NULL),
(433, 'Samsung', 'Galaxy A25', '2023-12-16', NULL, NULL, NULL),
(434, 'Samsung', 'Galaxy A26 5G', '2025-03-28', NULL, NULL, NULL),
(435, 'Samsung', 'Galaxy A27 5G', '2026-07-14', NULL, NULL, NULL),
(436, 'Samsung', 'Galaxy A3', '2014-12-01', NULL, NULL, NULL),
(437, 'Samsung', 'Galaxy A3 (2016)', '2015-12-01', NULL, NULL, NULL),
(438, 'Samsung', 'Galaxy A3 (2017)', '2017-01-01', NULL, NULL, NULL),
(439, 'Samsung', 'Galaxy A3 Duos', '2014-12-01', NULL, NULL, NULL),
(440, 'Samsung', 'Galaxy A30', '2019-03-01', NULL, NULL, NULL),
(441, 'Samsung', 'Galaxy A30s', '2019-09-11', NULL, NULL, NULL),
(442, 'Samsung', 'Galaxy A31', '2020-04-27', NULL, NULL, NULL),
(443, 'Samsung', 'Galaxy A32', '2021-02-25', NULL, NULL, NULL),
(444, 'Samsung', 'Galaxy A33 5G', '2022-04-20', NULL, NULL, NULL),
(445, 'Samsung', 'Galaxy A34', '2023-03-24', NULL, NULL, NULL),
(446, 'Samsung', 'Galaxy A35', '2024-03-15', NULL, NULL, NULL),
(447, 'Samsung', 'Galaxy A36 5G', '2025-03-28', NULL, NULL, NULL),
(448, 'Samsung', 'Galaxy A37 5G', '2026-04-10', NULL, NULL, NULL),
(449, 'Samsung', 'Galaxy A40', '2019-04-01', NULL, NULL, NULL),
(450, 'Samsung', 'Galaxy A41', '2020-03-18', NULL, NULL, NULL),
(451, 'Samsung', 'Galaxy A42 5G', '2020-11-11', NULL, NULL, NULL),
(452, 'Samsung', 'Galaxy A5', '2014-12-01', NULL, NULL, NULL),
(453, 'Samsung', 'Galaxy A5 (2016)', '2015-12-01', NULL, NULL, NULL),
(454, 'Samsung', 'Galaxy A5 (2017)', '2017-01-01', NULL, NULL, NULL),
(455, 'Samsung', 'Galaxy A5 Duos', '2014-11-01', NULL, NULL, NULL),
(456, 'Samsung', 'Galaxy A50', '2019-03-18', NULL, NULL, NULL),
(457, 'Samsung', 'Galaxy A50s', '2019-09-01', NULL, NULL, NULL),
(458, 'Samsung', 'Galaxy A51 5G', '2020-04-29', NULL, NULL, NULL),
(459, 'Samsung', 'Galaxy A51 5G UW', '2020-08-14', NULL, NULL, NULL),
(460, 'Samsung', 'Galaxy A52', '2021-03-26', NULL, NULL, NULL),
(461, 'Samsung', 'Galaxy A52s 5G', '2021-09-01', NULL, NULL, NULL),
(462, 'Samsung', 'Galaxy A53 5G', '2022-03-24', NULL, NULL, NULL),
(463, 'Samsung', 'Galaxy A54', '2023-03-24', NULL, NULL, NULL),
(464, 'Samsung', 'Galaxy A55', '2024-03-15', NULL, NULL, NULL),
(465, 'Samsung', 'Galaxy A56 5G', '2025-03-28', NULL, NULL, NULL),
(466, 'Samsung', 'Galaxy A57 5G', '2026-04-10', NULL, NULL, NULL),
(467, 'Samsung', 'Galaxy A6 (2018)', '2018-05-01', NULL, NULL, NULL),
(468, 'Samsung', 'Galaxy A6+ (2018)', '2018-05-01', NULL, NULL, NULL),
(469, 'Samsung', 'Galaxy A60', '2019-06-01', NULL, NULL, NULL),
(470, 'Samsung', 'Galaxy A6s', '2018-11-01', NULL, NULL, NULL),
(471, 'Samsung', 'Galaxy A7 (2016)', '2015-12-01', NULL, NULL, NULL),
(472, 'Samsung', 'Galaxy A7 (2017)', '2017-01-01', NULL, NULL, NULL),
(473, 'Samsung', 'Galaxy A7 (2018)', '2018-10-01', NULL, NULL, NULL),
(474, 'Samsung', 'Galaxy A7 Duos', '2015-02-01', NULL, NULL, NULL),
(475, 'Samsung', 'Galaxy A70', '2019-05-01', NULL, NULL, NULL),
(476, 'Samsung', 'Galaxy A70s', '2019-09-01', NULL, NULL, NULL),
(477, 'Samsung', 'Galaxy A71 5G', '2020-06-15', NULL, NULL, NULL),
(478, 'Samsung', 'Galaxy A71 5G UW', '2020-07-16', NULL, NULL, NULL),
(479, 'Samsung', 'Galaxy A72', '2021-03-26', NULL, NULL, NULL),
(480, 'Samsung', 'Galaxy A73 5G', '2022-04-22', NULL, NULL, NULL),
(481, 'Samsung', 'Galaxy A8', '2015-08-01', NULL, NULL, NULL),
(482, 'Samsung', 'Galaxy A8 (2016)', '2016-10-01', NULL, NULL, NULL),
(483, 'Samsung', 'Galaxy A8 (2018)', '2018-01-01', NULL, NULL, NULL),
(484, 'Samsung', 'Galaxy A8 (2018) Enterprise', '2018-01-01', NULL, NULL, NULL),
(485, 'Samsung', 'Galaxy A8 Duos', '2015-08-01', NULL, NULL, NULL),
(486, 'Samsung', 'Galaxy A8 Star', '2018-06-01', NULL, NULL, NULL),
(487, 'Samsung', 'Galaxy A8+ (2018)', '2018-01-01', NULL, NULL, NULL),
(488, 'Samsung', 'Galaxy A80', '2019-05-01', NULL, NULL, NULL),
(489, 'Samsung', 'Galaxy A82 5G', '2021-05-05', NULL, NULL, NULL),
(490, 'Samsung', 'Galaxy A8s', '2018-12-01', NULL, NULL, NULL),
(491, 'Samsung', 'Galaxy A9 (2016)', '2016-01-01', NULL, NULL, NULL),
(492, 'Samsung', 'Galaxy A9 (2018)', '2018-11-01', NULL, NULL, NULL),
(493, 'Samsung', 'Galaxy A9 Pro (2016)', '2016-05-01', NULL, NULL, NULL),
(494, 'Samsung', 'Galaxy A90 5G', '2019-09-03', NULL, NULL, NULL),
(495, 'Samsung', 'Galaxy Ace 4', '2014-08-01', NULL, NULL, NULL),
(496, 'Samsung', 'Galaxy Ace 4 LTE G313', '2014-08-01', NULL, NULL, NULL),
(497, 'Samsung', 'Galaxy Ace NXT', '2014-08-01', NULL, NULL, NULL),
(498, 'Samsung', 'Galaxy Ace Style', '2014-05-01', NULL, NULL, NULL),
(499, 'Samsung', 'Galaxy Ace Style LTE G357', '2014-09-01', NULL, NULL, NULL),
(500, 'Samsung', 'Galaxy Alpha', '2014-09-01', NULL, NULL, NULL),
(501, 'Samsung', 'Galaxy Alpha (S801)', '2014-09-01', NULL, NULL, NULL),
(502, 'Samsung', 'Galaxy Avant', '2014-07-01', NULL, NULL, NULL),
(503, 'Samsung', 'Galaxy Beam2', '2014-07-01', NULL, NULL, NULL),
(504, 'Samsung', 'Galaxy C5', '2016-06-01', NULL, NULL, NULL),
(505, 'Samsung', 'Galaxy C5 Pro', '2017-03-01', NULL, NULL, NULL),
(506, 'Samsung', 'Galaxy C55 5G', '2024-04-22', NULL, NULL, NULL),
(507, 'Samsung', 'Galaxy C7', '2016-06-01', NULL, NULL, NULL),
(508, 'Samsung', 'Galaxy C7 (2017)', '2017-10-01', NULL, NULL, NULL),
(509, 'Samsung', 'Galaxy C7 Pro', '2017-02-01', NULL, NULL, NULL),
(510, 'Samsung', 'Galaxy C9 Pro', '2016-11-01', NULL, NULL, NULL),
(511, 'Samsung', 'Galaxy Core II', '2014-07-01', NULL, NULL, NULL),
(512, 'Samsung', 'Galaxy Core LTE', '2014-05-01', NULL, NULL, NULL),
(513, 'Samsung', 'Galaxy Core LTE G386W', '2014-11-01', NULL, NULL, NULL),
(514, 'Samsung', 'Galaxy Core Lite LTE', '2014-06-01', NULL, NULL, NULL),
(515, 'Samsung', 'Galaxy Core Prime', '2014-11-01', NULL, NULL, NULL),
(516, 'Samsung', 'Galaxy E5', '2015-02-01', NULL, NULL, NULL),
(517, 'Samsung', 'Galaxy E7', '2015-02-01', NULL, NULL, NULL),
(518, 'Samsung', 'Galaxy Express Prime', '2016-04-01', NULL, NULL, NULL),
(519, 'Samsung', 'Galaxy F02s', '2021-04-09', NULL, NULL, NULL),
(520, 'Samsung', 'Galaxy F04', '2023-01-12', NULL, NULL, NULL),
(521, 'Samsung', 'Galaxy F05', '2024-09-17', NULL, NULL, NULL),
(522, 'Samsung', 'Galaxy F06 5G', '2025-02-12', NULL, NULL, NULL),
(523, 'Samsung', 'Galaxy F07', '2025-10-04', NULL, NULL, NULL),
(524, 'Samsung', 'Galaxy F12', '2021-04-12', NULL, NULL, NULL),
(525, 'Samsung', 'Galaxy F13', '2022-06-29', NULL, NULL, NULL),
(526, 'Samsung', 'Galaxy F14', '2024-09-05', NULL, NULL, NULL),
(527, 'Samsung', 'Galaxy F15 5G', '2024-04-03', NULL, NULL, NULL),
(528, 'Samsung', 'Galaxy F16 5G', '2025-03-13', NULL, NULL, NULL),
(529, 'Samsung', 'Galaxy F17 5G', '2025-09-11', NULL, NULL, NULL),
(530, 'Samsung', 'Galaxy F22', '2021-07-13', NULL, NULL, NULL),
(531, 'Samsung', 'Galaxy F23', '2022-03-16', NULL, NULL, NULL),
(532, 'Samsung', 'Galaxy F34 5G', '2023-08-07', NULL, NULL, NULL),
(533, 'Samsung', 'Galaxy F36 5G', '2025-07-22', NULL, NULL, NULL),
(534, 'Samsung', 'Galaxy F41', '2020-10-16', NULL, NULL, NULL),
(535, 'Samsung', 'Galaxy F42 5G', '2021-10-03', NULL, NULL, NULL),
(536, 'Samsung', 'Galaxy F52 5G', '2021-06-01', NULL, NULL, NULL),
(537, 'Samsung', 'Galaxy F54 5G', '2023-06-06', NULL, NULL, NULL),
(538, 'Samsung', 'Galaxy F55 5G', '2024-05-27', NULL, NULL, NULL),
(539, 'Samsung', 'Galaxy F56 5G', '2025-05-14', NULL, NULL, NULL),
(540, 'Samsung', 'Galaxy F62', '2021-02-22', NULL, NULL, NULL),
(541, 'Samsung', 'Galaxy F70 Pro 5G', '2026-08-03', NULL, NULL, NULL),
(542, 'Samsung', 'Galaxy F70e 5G', '2026-02-17', NULL, NULL, NULL),
(543, 'Samsung', 'Galaxy Fold 5G', '2019-11-20', NULL, NULL, NULL),
(544, 'Samsung', 'Galaxy Folder', '2015-07-01', NULL, NULL, NULL),
(545, 'Samsung', 'Galaxy Folder2', '2017-07-01', NULL, NULL, NULL),
(546, 'Samsung', 'Galaxy Grand Max', '2015-01-01', NULL, NULL, NULL),
(547, 'Samsung', 'Galaxy Grand Neo', '2014-02-01', NULL, NULL, NULL),
(548, 'Samsung', 'Galaxy Grand Prime', '2014-10-01', NULL, NULL, NULL),
(549, 'Samsung', 'Galaxy Grand Prime Duos TV', '2014-10-01', NULL, NULL, NULL),
(550, 'Samsung', 'Galaxy Grand Prime Plus', '2016-11-01', NULL, NULL, NULL),
(551, 'Samsung', 'Galaxy J Max', '2016-08-01', NULL, NULL, NULL),
(552, 'Samsung', 'Galaxy J1 (2016)', '2016-01-01', NULL, NULL, NULL),
(553, 'Samsung', 'Galaxy J1 4G', '2015-03-01', NULL, NULL, NULL),
(554, 'Samsung', 'Galaxy J1 Ace', '2015-10-01', NULL, NULL, NULL),
(555, 'Samsung', 'Galaxy J1 Nxt', '2016-02-01', NULL, NULL, NULL),
(556, 'Samsung', 'Galaxy J1 mini prime', '2016-12-01', NULL, NULL, NULL),
(557, 'Samsung', 'Galaxy J2', '2015-09-01', NULL, NULL, NULL),
(558, 'Samsung', 'Galaxy J2 (2016)', '2016-07-01', NULL, NULL, NULL),
(559, 'Samsung', 'Galaxy J2 (2017)', '2017-10-01', NULL, NULL, NULL),
(560, 'Samsung', 'Galaxy J2 Core', '2018-08-01', NULL, NULL, NULL),
(561, 'Samsung', 'Galaxy J2 Core (2020)', '2020-04-27', NULL, NULL, NULL),
(562, 'Samsung', 'Galaxy J2 Prime', '2016-11-01', NULL, NULL, NULL),
(563, 'Samsung', 'Galaxy J2 Pro (2016)', '2016-07-01', NULL, NULL, NULL),
(564, 'Samsung', 'Galaxy J2 Pro (2018)', '2018-01-01', NULL, NULL, NULL),
(565, 'Samsung', 'Galaxy J3 (2016)', '2016-05-06', NULL, NULL, NULL),
(566, 'Samsung', 'Galaxy J3 (2017)', '2017-07-01', NULL, NULL, NULL),
(567, 'Samsung', 'Galaxy J3 (2018)', '2018-06-01', NULL, NULL, NULL),
(568, 'Samsung', 'Galaxy J3 Emerge', '2017-01-01', NULL, NULL, NULL),
(569, 'Samsung', 'Galaxy J3 Pro', '2016-06-01', NULL, NULL, NULL),
(570, 'Samsung', 'Galaxy J4', '2018-05-01', NULL, NULL, NULL),
(571, 'Samsung', 'Galaxy J4 Core', '2018-11-01', NULL, NULL, NULL),
(572, 'Samsung', 'Galaxy J4+', '2018-10-01', NULL, NULL, NULL),
(573, 'Samsung', 'Galaxy J5', '2015-07-28', NULL, NULL, NULL),
(574, 'Samsung', 'Galaxy J5 (2016)', '2016-04-01', NULL, NULL, NULL),
(575, 'Samsung', 'Galaxy J5 (2017)', '2017-06-01', NULL, NULL, NULL),
(576, 'Samsung', 'Galaxy J5 Prime', '2016-10-01', NULL, NULL, NULL),
(577, 'Samsung', 'Galaxy J6', '2018-05-01', NULL, NULL, NULL),
(578, 'Samsung', 'Galaxy J6+', '2018-10-01', NULL, NULL, NULL),
(579, 'Samsung', 'Galaxy J7', '2015-07-16', NULL, NULL, NULL),
(580, 'Samsung', 'Galaxy J7 (2016)', '2016-04-01', NULL, NULL, NULL),
(581, 'Samsung', 'Galaxy J7 (2017)', '2017-07-01', NULL, NULL, NULL),
(582, 'Samsung', 'Galaxy J7 (2018)', '2018-07-01', NULL, NULL, NULL),
(583, 'Samsung', 'Galaxy J7 Duo', '2018-04-01', NULL, NULL, NULL),
(584, 'Samsung', 'Galaxy J7 Max', '2017-06-01', NULL, NULL, NULL),
(585, 'Samsung', 'Galaxy J7 Neo', '2017-07-01', NULL, NULL, NULL),
(586, 'Samsung', 'Galaxy J7 Prime', '2016-11-30', NULL, NULL, NULL),
(587, 'Samsung', 'Galaxy J7 Prime 2', '2018-04-01', NULL, NULL, NULL),
(588, 'Samsung', 'Galaxy J7 Pro', '2017-07-01', NULL, NULL, NULL),
(589, 'Samsung', 'Galaxy J7 Top', '2018-07-01', NULL, NULL, NULL),
(590, 'Samsung', 'Galaxy J7 V', '2017-03-01', NULL, NULL, NULL),
(591, 'Samsung', 'Galaxy J8', '2018-07-01', NULL, NULL, NULL),
(592, 'Samsung', 'Galaxy K zoom', '2014-06-01', NULL, NULL, NULL),
(593, 'Samsung', 'Galaxy M01', '2020-06-02', NULL, NULL, NULL),
(594, 'Samsung', 'Galaxy M01 Core', '2020-07-29', NULL, NULL, NULL),
(595, 'Samsung', 'Galaxy M01s', '2020-07-16', NULL, NULL, NULL),
(596, 'Samsung', 'Galaxy M02', '2021-02-09', NULL, NULL, NULL),
(597, 'Samsung', 'Galaxy M02s', '2021-01-07', NULL, NULL, NULL),
(598, 'Samsung', 'Galaxy M04', '2022-12-16', NULL, NULL, NULL),
(599, 'Samsung', 'Galaxy M05', '2024-09-12', NULL, NULL, NULL),
(600, 'Samsung', 'Galaxy M06 5G', '2025-02-27', NULL, NULL, NULL),
(601, 'Samsung', 'Galaxy M07', '2025-10-01', NULL, NULL, NULL),
(602, 'Samsung', 'Galaxy M10', '2019-02-01', NULL, NULL, NULL),
(603, 'Samsung', 'Galaxy M10s', '2019-09-01', NULL, NULL, NULL),
(604, 'Samsung', 'Galaxy M11', '2020-05-04', NULL, NULL, NULL),
(605, 'Samsung', 'Galaxy M12', '2021-04-30', NULL, NULL, NULL),
(606, 'Samsung', 'Galaxy M12 (India)', '2021-03-18', NULL, NULL, NULL),
(607, 'Samsung', 'Galaxy M13', '2022-07-01', NULL, NULL, NULL),
(608, 'Samsung', 'Galaxy M13 (India)', '2022-07-23', NULL, NULL, NULL),
(609, 'Samsung', 'Galaxy M14', '2024-03-07', NULL, NULL, NULL),
(610, 'Samsung', 'Galaxy M15', '2024-04-05', NULL, NULL, NULL),
(611, 'Samsung', 'Galaxy M16 5G', '2025-02-27', NULL, NULL, NULL),
(612, 'Samsung', 'Galaxy M17 5G', '2025-10-13', NULL, NULL, NULL),
(613, 'Samsung', 'Galaxy M17e 5G', '2026-03-20', NULL, NULL, NULL),
(614, 'Samsung', 'Galaxy M20', '2019-02-01', NULL, NULL, NULL),
(615, 'Samsung', 'Galaxy M21', '2020-03-23', NULL, NULL, NULL),
(616, 'Samsung', 'Galaxy M21 2021', '2021-07-26', NULL, NULL, NULL),
(617, 'Samsung', 'Galaxy M21s', '2020-11-06', NULL, NULL, NULL),
(618, 'Samsung', 'Galaxy M22', '2021-10-13', NULL, NULL, NULL),
(619, 'Samsung', 'Galaxy M23 5G', '2022-04-08', NULL, NULL, NULL),
(620, 'Samsung', 'Galaxy M30', '2019-03-01', NULL, NULL, NULL),
(621, 'Samsung', 'Galaxy M30s', '2019-10-30', NULL, NULL, NULL),
(622, 'Samsung', 'Galaxy M31', '2020-03-05', NULL, NULL, NULL),
(623, 'Samsung', 'Galaxy M31 Prime', '2020-10-17', NULL, NULL, NULL),
(624, 'Samsung', 'Galaxy M31s', '2021-02-09', NULL, NULL, NULL),
(625, 'Samsung', 'Galaxy M32', '2021-06-28', NULL, NULL, NULL),
(626, 'Samsung', 'Galaxy M33', '2022-04-08', NULL, NULL, NULL),
(627, 'Samsung', 'Galaxy M34 5G', '2023-07-07', NULL, NULL, NULL),
(628, 'Samsung', 'Galaxy M35', '2024-05-24', NULL, NULL, NULL),
(629, 'Samsung', 'Galaxy M36 5G', '2025-07-12', NULL, NULL, NULL),
(630, 'Samsung', 'Galaxy M40', '2019-06-01', NULL, NULL, NULL),
(631, 'Samsung', 'Galaxy M42 5G', '2021-04-30', NULL, NULL, NULL),
(632, 'Samsung', 'Galaxy M44 5G', '2023-11-10', NULL, NULL, NULL),
(633, 'Samsung', 'Galaxy M47 5G', '2026-07-04', NULL, NULL, NULL),
(634, 'Samsung', 'Galaxy M51', '2020-08-06', NULL, NULL, NULL),
(635, 'Samsung', 'Galaxy M52 5G', '2021-10-03', NULL, NULL, NULL),
(636, 'Samsung', 'Galaxy M53', '2022-04-22', NULL, NULL, NULL),
(637, 'Samsung', 'Galaxy M54 5G', '2023-04-04', NULL, NULL, NULL),
(638, 'Samsung', 'Galaxy M55', '2024-03-28', NULL, NULL, NULL),
(639, 'Samsung', 'Galaxy M55s 5G', '2024-09-24', NULL, NULL, NULL),
(640, 'Samsung', 'Galaxy M56 5G', '2025-04-17', NULL, NULL, NULL),
(641, 'Samsung', 'Galaxy M62', '2021-03-03', NULL, NULL, NULL),
(642, 'Samsung', 'Galaxy Mega 2', '2014-09-01', NULL, NULL, NULL),
(643, 'Samsung', 'Galaxy Note 3 Neo', '2014-02-01', NULL, NULL, NULL),
(644, 'Samsung', 'Galaxy Note 3 Neo Duos', '2014-02-01', NULL, NULL, NULL),
(645, 'Samsung', 'Galaxy Note 4 Duos', '2014-10-01', NULL, NULL, NULL),
(646, 'Samsung', 'Galaxy Note 5', '2015-08-01', NULL, NULL, NULL),
(647, 'Samsung', 'Galaxy Note 5 (USA)', '2015-08-01', NULL, NULL, NULL),
(648, 'Samsung', 'Galaxy Note 5 Duos', '2015-08-01', NULL, NULL, NULL),
(649, 'Samsung', 'Galaxy Note 7 (USA)', '2016-08-01', NULL, NULL, NULL),
(650, 'Samsung', 'Galaxy Note 9', '2018-08-24', NULL, NULL, NULL),
(651, 'Samsung', 'Galaxy Note Edge', '2014-11-01', NULL, NULL, NULL),
(652, 'Samsung', 'Galaxy Note FE', '2017-07-01', NULL, NULL, NULL),
(653, 'Samsung', 'Galaxy Note10', '2019-08-23', NULL, NULL, NULL),
(654, 'Samsung', 'Galaxy Note10 Lite', '2020-01-03', NULL, NULL, NULL),
(655, 'Samsung', 'Galaxy Note10+', '2019-08-23', NULL, NULL, NULL),
(656, 'Samsung', 'Galaxy Note20 5G', '2020-08-21', NULL, NULL, NULL),
(657, 'Samsung', 'Galaxy Note20 Ultra 5G', '2020-08-21', NULL, NULL, NULL),
(658, 'Samsung', 'Galaxy Note4', '2014-10-01', NULL, NULL, NULL),
(659, 'Samsung', 'Galaxy Note7', '2016-09-01', NULL, NULL, NULL),
(660, 'Samsung', 'Galaxy Note8', '2017-09-01', NULL, NULL, NULL),
(661, 'Samsung', 'Galaxy On5', '2015-11-01', NULL, NULL, NULL),
(662, 'Samsung', 'Galaxy On5 Pro', '2016-07-01', NULL, NULL, NULL),
(663, 'Samsung', 'Galaxy On6', '2018-07-01', NULL, NULL, NULL),
(664, 'Samsung', 'Galaxy On7', '2015-11-01', NULL, NULL, NULL),
(665, 'Samsung', 'Galaxy On7 (2016)', '2016-10-01', NULL, NULL, NULL),
(666, 'Samsung', 'Galaxy On7 Pro', '2016-07-01', NULL, NULL, NULL),
(667, 'Samsung', 'Galaxy On8', '2016-10-01', NULL, NULL, NULL),
(668, 'Samsung', 'Galaxy Pocket 2', '2014-09-01', NULL, NULL, NULL),
(669, 'Samsung', 'Galaxy S Duos 3', '2014-08-01', NULL, NULL, NULL),
(670, 'Samsung', 'Galaxy S Light Luxury', '2018-05-01', NULL, NULL, NULL),
(671, 'Samsung', 'Galaxy S10', '2019-03-08', NULL, NULL, NULL),
(672, 'Samsung', 'Galaxy S10 Lite', '2020-01-03', NULL, NULL, NULL),
(673, 'Samsung', 'Galaxy S10+', '2019-03-08', NULL, NULL, NULL),
(674, 'Samsung', 'Galaxy S10e', '2019-03-08', NULL, NULL, NULL),
(675, 'Samsung', 'Galaxy S20 5G', '2020-03-06', NULL, NULL, NULL),
(676, 'Samsung', 'Galaxy S20 5G UW', '2020-06-04', NULL, NULL, NULL),
(677, 'Samsung', 'Galaxy S20 FE (2020)', '2020-10-02', NULL, NULL, NULL),
(678, 'Samsung', 'Galaxy S20 FE 5G', '2020-10-02', NULL, NULL, NULL),
(679, 'Samsung', 'Galaxy S20 Ultra 5G', '2020-03-06', NULL, NULL, NULL),
(680, 'Samsung', 'Galaxy S20+ 5G', '2020-03-06', NULL, NULL, NULL),
(681, 'Samsung', 'Galaxy S21 5G', '2021-01-29', NULL, NULL, NULL),
(682, 'Samsung', 'Galaxy S21 FE 5G', '2022-01-07', NULL, NULL, NULL),
(683, 'Samsung', 'Galaxy S21 Ultra 5G', '2021-01-29', NULL, NULL, NULL),
(684, 'Samsung', 'Galaxy S21+ 5G', '2021-01-29', NULL, NULL, NULL),
(685, 'Samsung', 'Galaxy S22 5G', '2022-02-25', NULL, NULL, NULL),
(686, 'Samsung', 'Galaxy S22 Ultra 5G', '2022-02-25', NULL, NULL, NULL),
(687, 'Samsung', 'Galaxy S22+ 5G', '2022-02-25', NULL, NULL, NULL),
(688, 'Samsung', 'Galaxy S23', '2023-02-17', NULL, NULL, NULL),
(689, 'Samsung', 'Galaxy S23 FE', '2023-10-05', NULL, NULL, NULL),
(690, 'Samsung', 'Galaxy S23 Ultra', '2023-02-17', NULL, NULL, NULL),
(691, 'Samsung', 'Galaxy S23+', '2023-02-17', NULL, NULL, NULL),
(692, 'Samsung', 'Galaxy S24', '2024-01-24', NULL, NULL, NULL),
(693, 'Samsung', 'Galaxy S24 FE', '2024-10-03', NULL, NULL, NULL),
(694, 'Samsung', 'Galaxy S24 Ultra', '2024-01-24', NULL, NULL, NULL),
(695, 'Samsung', 'Galaxy S24+', '2024-01-24', NULL, NULL, NULL),
(696, 'Samsung', 'Galaxy S25', '2025-02-03', NULL, NULL, NULL),
(697, 'Samsung', 'Galaxy S25 Edge', '2025-05-29', NULL, NULL, NULL),
(698, 'Samsung', 'Galaxy S25 FE', '2025-09-04', NULL, NULL, NULL),
(699, 'Samsung', 'Galaxy S25 Ultra', '2025-02-03', NULL, NULL, NULL),
(700, 'Samsung', 'Galaxy S25+', '2025-02-03', NULL, NULL, NULL),
(701, 'Samsung', 'Galaxy S26', '2026-03-06', NULL, NULL, NULL),
(702, 'Samsung', 'Galaxy S26 FE', '2026-09-04', NULL, NULL, NULL),
(703, 'Samsung', 'Galaxy S26 Ultra', '2026-03-06', NULL, NULL, NULL),
(704, 'Samsung', 'Galaxy S26+', '2026-03-06', NULL, NULL, NULL),
(705, 'Samsung', 'Galaxy S4 mini I9195I', '2015-06-01', NULL, NULL, NULL),
(706, 'Samsung', 'Galaxy S5', '2014-04-01', NULL, NULL, NULL),
(707, 'Samsung', 'Galaxy S5 (octa-core)', '2014-04-01', NULL, NULL, NULL),
(708, 'Samsung', 'Galaxy S5 Active', '2014-05-01', NULL, NULL, NULL),
(709, 'Samsung', 'Galaxy S5 Duos', '2014-06-01', NULL, NULL, NULL),
(710, 'Samsung', 'Galaxy S5 LTE-A G901F', '2014-08-01', NULL, NULL, NULL),
(711, 'Samsung', 'Galaxy S5 LTE-A G906S', '2014-07-01', NULL, NULL, NULL),
(712, 'Samsung', 'Galaxy S5 Neo', '2015-08-01', NULL, NULL, NULL),
(713, 'Samsung', 'Galaxy S5 Plus', '2014-11-01', NULL, NULL, NULL),
(714, 'Samsung', 'Galaxy S5 Sport', '2014-06-01', NULL, NULL, NULL),
(715, 'Samsung', 'Galaxy S5 mini', '2014-07-01', NULL, NULL, NULL),
(716, 'Samsung', 'Galaxy S5 mini Duos', '2014-08-01', NULL, NULL, NULL),
(717, 'Samsung', 'Galaxy S6', '2015-04-01', NULL, NULL, NULL),
(718, 'Samsung', 'Galaxy S6 (USA)', '2015-04-01', NULL, NULL, NULL),
(719, 'Samsung', 'Galaxy S6 Duos', '2015-06-01', NULL, NULL, NULL),
(720, 'Samsung', 'Galaxy S6 active', '2015-06-01', NULL, NULL, NULL),
(721, 'Samsung', 'Galaxy S6 edge', '2015-04-01', NULL, NULL, NULL),
(722, 'Samsung', 'Galaxy S6 edge (USA)', '2015-04-01', NULL, NULL, NULL),
(723, 'Samsung', 'Galaxy S6 edge+', '2015-08-01', NULL, NULL, NULL),
(724, 'Samsung', 'Galaxy S6 edge+ (USA)', '2015-08-01', NULL, NULL, NULL),
(725, 'Samsung', 'Galaxy S6 edge+ Duos', '2015-08-01', NULL, NULL, NULL),
(726, 'Samsung', 'Galaxy S7', '2016-03-11', NULL, NULL, NULL),
(727, 'Samsung', 'Galaxy S7 active', '2016-06-01', NULL, NULL, NULL),
(728, 'Samsung', 'Galaxy S7 edge', '2016-03-11', NULL, NULL, NULL),
(729, 'Samsung', 'Galaxy S8', '2017-04-24', NULL, NULL, NULL),
(730, 'Samsung', 'Galaxy S8 Active', '2017-08-01', NULL, NULL, NULL),
(731, 'Samsung', 'Galaxy S8+', '2017-04-01', NULL, NULL, NULL),
(732, 'Samsung', 'Galaxy S9', '2018-03-09', NULL, NULL, NULL),
(733, 'Samsung', 'Galaxy S9+', '2018-03-01', NULL, NULL, NULL),
(734, 'Samsung', 'Galaxy Star 2', '2014-08-01', NULL, NULL, NULL),
(735, 'Samsung', 'Galaxy Star 2 Plus', '2014-08-01', NULL, NULL, NULL),
(736, 'Samsung', 'Galaxy Star Trios S5283', '2014-05-01', NULL, NULL, NULL),
(737, 'Samsung', 'Galaxy V', '2014-09-01', NULL, NULL, NULL),
(738, 'Samsung', 'Galaxy V Plus', '2015-07-01', NULL, NULL, NULL),
(739, 'Samsung', 'Galaxy View2', '2019-04-01', NULL, NULL, NULL),
(740, 'Samsung', 'Galaxy W', '2014-09-01', NULL, NULL, NULL),
(741, 'Samsung', 'Galaxy XCover Pro', '2020-01-01', NULL, NULL, NULL),
(742, 'Samsung', 'Galaxy XCover5', '2021-03-12', NULL, NULL, NULL),
(743, 'Samsung', 'Galaxy XCover6 Pro', '2022-07-13', NULL, NULL, NULL),
(744, 'Samsung', 'Galaxy XCover7', '2024-01-10', NULL, NULL, NULL),
(745, 'Samsung', 'Galaxy XCover7 Pro', '2025-05-07', NULL, NULL, NULL),
(746, 'Samsung', 'Galaxy Xcover 3', '2015-04-01', NULL, NULL, NULL),
(747, 'Samsung', 'Galaxy Xcover 4', '2017-04-01', NULL, NULL, NULL),
(748, 'Samsung', 'Galaxy Xcover 4s', '2019-07-01', NULL, NULL, NULL),
(749, 'Samsung', 'Galaxy Xcover FieldPro', '2020-04-06', NULL, NULL, NULL),
(750, 'Samsung', 'Galaxy Xcover3 G389F', '2016-04-01', NULL, NULL, NULL),
(751, 'Samsung', 'Galaxy Young 2', '2014-10-01', NULL, NULL, NULL),
(752, 'Samsung', 'Galaxy Z Flip 5G', '2020-08-07', NULL, NULL, NULL),
(753, 'Samsung', 'Galaxy Z Flip3 5G', '2021-08-27', NULL, NULL, NULL),
(754, 'Samsung', 'Galaxy Z Flip4', '2022-08-25', NULL, NULL, NULL),
(755, 'Samsung', 'Galaxy Z Flip5', '2023-08-11', NULL, NULL, NULL),
(756, 'Samsung', 'Galaxy Z Flip6', '2024-07-24', NULL, NULL, NULL),
(757, 'Samsung', 'Galaxy Z Flip7', '2025-07-25', NULL, NULL, NULL),
(758, 'Samsung', 'Galaxy Z Flip7 FE', '2025-07-25', NULL, NULL, NULL),
(759, 'Samsung', 'Galaxy Z Flip8', '2026-08-07', NULL, NULL, NULL),
(760, 'Samsung', 'Galaxy Z Fold Special Edition', '2024-10-24', NULL, NULL, NULL),
(761, 'Samsung', 'Galaxy Z Fold2 5G', '2020-11-04', NULL, NULL, NULL),
(762, 'Samsung', 'Galaxy Z Fold3 5G', '2021-08-27', NULL, NULL, NULL),
(763, 'Samsung', 'Galaxy Z Fold4', '2022-08-25', NULL, NULL, NULL),
(764, 'Samsung', 'Galaxy Z Fold5', '2023-08-11', NULL, NULL, NULL),
(765, 'Samsung', 'Galaxy Z Fold6', '2024-07-24', NULL, NULL, NULL),
(766, 'Samsung', 'Galaxy Z Fold7', '2025-07-25', NULL, NULL, NULL),
(767, 'Samsung', 'Galaxy Z Fold8', '2026-08-07', NULL, NULL, NULL),
(768, 'Samsung', 'Galaxy Z Fold8 Ultra', '2026-08-07', NULL, NULL, NULL),
(769, 'Samsung', 'Galaxy Z TriFold', '2025-12-01', NULL, NULL, NULL),
(770, 'Samsung', 'I8200 Galaxy S III mini VE', '2014-03-01', NULL, NULL, NULL),
(771, 'Samsung', 'I9300I Galaxy S3 Neo', '2014-04-01', NULL, NULL, NULL),
(772, 'Samsung', 'I9301I Galaxy S3 Neo', '2014-06-01', NULL, NULL, NULL),
(773, 'Samsung', 'W22 5G', '2021-10-13', NULL, NULL, NULL),
(774, 'Samsung', 'W23', '2022-10-21', NULL, NULL, NULL),
(775, 'Samsung', 'W23 Flip', '2022-10-21', NULL, NULL, NULL),
(776, 'Samsung', 'W24', '2023-09-15', NULL, NULL, NULL),
(777, 'Samsung', 'W24 Flip', '2023-09-15', NULL, NULL, NULL),
(778, 'Samsung', 'W25', '2024-11-06', NULL, NULL, NULL),
(779, 'Samsung', 'W25 Flip', '2024-11-06', NULL, NULL, NULL),
(780, 'Samsung', 'W26', '2025-10-11', NULL, NULL, NULL),
(781, 'Samsung', 'Z1', '2015-01-01', NULL, NULL, NULL),
(782, 'Samsung', 'Z2', '2016-08-01', NULL, NULL, NULL),
(783, 'Samsung', 'Z3', '2015-10-01', NULL, NULL, NULL),
(784, 'Samsung', 'Z3 Corporate', '2016-06-01', NULL, NULL, NULL),
(785, 'Samsung', 'Z4', '2017-06-01', NULL, NULL, NULL),
(786, 'Xiaomi', '11 Lite 5G NE', '2021-10-02', NULL, NULL, NULL),
(787, 'Xiaomi', '11T', '2021-10-05', NULL, NULL, NULL),
(788, 'Xiaomi', '11T Pro', '2021-10-05', NULL, NULL, NULL),
(789, 'Xiaomi', '12', '2021-12-31', NULL, NULL, NULL),
(790, 'Xiaomi', '12 Pro', '2021-12-31', NULL, NULL, NULL),
(791, 'Xiaomi', '12T', '2022-10-06', NULL, NULL, NULL),
(792, 'Xiaomi', '12T Pro', '2022-10-06', NULL, NULL, NULL),
(793, 'Xiaomi', '12X', '2021-12-31', NULL, NULL, NULL);
INSERT INTO `phone_model` (`model_id`, `brand`, `model_name`, `release_date`, `repairability_index`, `energy_class`, `assembly_country`) VALUES
(794, 'Xiaomi', '13', '2022-12-14', NULL, NULL, NULL),
(795, 'Xiaomi', '13 Lite', '2023-03-08', NULL, NULL, NULL),
(796, 'Xiaomi', '13 Pro', '2022-12-14', NULL, NULL, NULL),
(797, 'Xiaomi', '13 Ultra', '2023-04-21', NULL, NULL, NULL),
(798, 'Xiaomi', '13T', '2023-09-26', NULL, NULL, NULL),
(799, 'Xiaomi', '13T Pro', '2023-09-26', NULL, NULL, NULL),
(800, 'Xiaomi', '14', '2023-11-01', NULL, NULL, NULL),
(801, 'Xiaomi', '14 Ultra', '2024-02-22', NULL, NULL, NULL),
(802, 'Xiaomi', '14T', '2024-09-26', NULL, NULL, NULL),
(803, 'Xiaomi', '14T Pro', '2024-09-26', NULL, NULL, NULL),
(804, 'Xiaomi', 'Mi 10 5G', '2020-02-14', NULL, NULL, NULL),
(805, 'Xiaomi', 'Mi 10T 5G', '2020-10-13', NULL, NULL, NULL),
(806, 'Xiaomi', 'Mi 10T Pro 5G', '2020-10-13', NULL, NULL, NULL),
(807, 'Xiaomi', 'Mi 11', '2021-01-01', NULL, NULL, NULL),
(808, 'Xiaomi', 'Mi 11 Lite', '2021-04-16', NULL, NULL, NULL),
(809, 'Xiaomi', 'Mi 11 Pro', '2021-04-02', NULL, NULL, NULL),
(810, 'Xiaomi', 'Mi Note 10 Lite', '2020-05-09', NULL, NULL, NULL),
(811, 'Xiaomi', 'Mix Flip', '2024-07-19', NULL, NULL, NULL),
(812, 'Xiaomi', 'Poco C40', '2022-06-17', NULL, NULL, NULL),
(813, 'Xiaomi', 'Poco C65', '2023-11-06', NULL, NULL, NULL),
(814, 'Xiaomi', 'Poco F2 Pro', '2020-05-19', NULL, NULL, NULL),
(815, 'Xiaomi', 'Poco F3', '2021-03-27', NULL, NULL, NULL),
(816, 'Xiaomi', 'Poco F4', '2022-06-27', NULL, NULL, NULL),
(817, 'Xiaomi', 'Poco F4 GT', '2022-04-28', NULL, NULL, NULL),
(818, 'Xiaomi', 'Poco F5', '2023-05-01', NULL, NULL, NULL),
(819, 'Xiaomi', 'Poco F5 Pro', '2023-05-01', NULL, NULL, NULL),
(820, 'Xiaomi', 'Poco F6', '2024-05-23', NULL, NULL, NULL),
(821, 'Xiaomi', 'Poco F6 Pro', '2024-05-23', NULL, NULL, NULL),
(822, 'Xiaomi', 'Poco M3', '2020-11-27', NULL, NULL, NULL),
(823, 'Xiaomi', 'Poco M3 Pro 5G', '2021-05-22', NULL, NULL, NULL),
(824, 'Xiaomi', 'Poco M4 5G', '2022-10-07', NULL, NULL, NULL),
(825, 'Xiaomi', 'Poco M4 Pro', '2022-03-16', NULL, NULL, NULL),
(826, 'Xiaomi', 'Poco M5', '2022-09-13', NULL, NULL, NULL),
(827, 'Xiaomi', 'Poco M5s', '2022-09-06', NULL, NULL, NULL),
(828, 'Xiaomi', 'Poco M6 4G', '2024-06-13', NULL, NULL, NULL),
(829, 'Xiaomi', 'Poco M6 Pro', '2024-01-12', NULL, NULL, NULL),
(830, 'Xiaomi', 'Poco X3 GT', '2021-08-19', NULL, NULL, NULL),
(831, 'Xiaomi', 'Poco X3 NFC', '2020-09-08', NULL, NULL, NULL),
(832, 'Xiaomi', 'Poco X3 Pro', '2021-03-24', NULL, NULL, NULL),
(833, 'Xiaomi', 'Poco X4 GT', '2022-06-27', NULL, NULL, NULL),
(834, 'Xiaomi', 'Poco X4 Pro 5G', '2022-03-23', NULL, NULL, NULL),
(835, 'Xiaomi', 'Poco X5', '2023-02-07', NULL, NULL, NULL),
(836, 'Xiaomi', 'Poco X5 Pro', '2023-02-07', NULL, NULL, NULL),
(837, 'Xiaomi', 'Poco X6', '2024-01-12', NULL, NULL, NULL),
(838, 'Xiaomi', 'Poco X6 Pro', '2024-01-12', NULL, NULL, NULL),
(839, 'Xiaomi', 'Redmi 10 2022', '2022-05-11', NULL, NULL, NULL),
(840, 'Xiaomi', 'Redmi 10 5G', '2022-09-23', NULL, NULL, NULL),
(841, 'Xiaomi', 'Redmi 10A', '2022-03-31', NULL, NULL, NULL),
(842, 'Xiaomi', 'Redmi 10C', '2022-03-23', NULL, NULL, NULL),
(843, 'Xiaomi', 'Redmi 12 5G', '2023-08-04', NULL, NULL, NULL),
(844, 'Xiaomi', 'Redmi 12C', '2023-01-01', NULL, NULL, NULL),
(845, 'Xiaomi', 'Redmi 13', '2024-06-03', NULL, NULL, NULL),
(846, 'Xiaomi', 'Redmi 13C 5G', '2023-12-16', NULL, NULL, NULL),
(847, 'Xiaomi', 'Redmi 14C', '2024-08-30', NULL, NULL, NULL),
(848, 'Xiaomi', 'Redmi 9', '2020-06-10', NULL, NULL, NULL),
(849, 'Xiaomi', 'Redmi 9A', '2020-07-07', NULL, NULL, NULL),
(850, 'Xiaomi', 'Redmi 9C', '2020-08-12', NULL, NULL, NULL),
(851, 'Xiaomi', 'Redmi 9T', '2021-01-18', NULL, NULL, NULL),
(852, 'Xiaomi', 'Redmi A1+', '2022-09-23', NULL, NULL, NULL),
(853, 'Xiaomi', 'Redmi A2', '2023-03-24', NULL, NULL, NULL),
(854, 'Xiaomi', 'Redmi A2+', '2023-03-24', NULL, NULL, NULL),
(855, 'Xiaomi', 'Redmi A3', '2024-02-23', NULL, NULL, NULL),
(856, 'Xiaomi', 'Redmi A3x', '2024-05-24', NULL, NULL, NULL),
(857, 'Xiaomi', 'Redmi Note 10 5G', '2021-04-28', NULL, NULL, NULL),
(858, 'Xiaomi', 'Redmi Note 10 Pro', '2021-03-24', NULL, NULL, NULL),
(859, 'Xiaomi', 'Redmi Note 10S', '2021-04-28', NULL, NULL, NULL),
(860, 'Xiaomi', 'Redmi Note 11', '2022-02-09', NULL, NULL, NULL),
(861, 'Xiaomi', 'Redmi Note 11 Pro', '2022-02-18', NULL, NULL, NULL),
(862, 'Xiaomi', 'Redmi Note 11 Pro+ 5G', '2021-11-01', NULL, NULL, NULL),
(863, 'Xiaomi', 'Redmi Note 11S 5G', '2022-04-23', NULL, NULL, NULL),
(864, 'Xiaomi', 'Redmi Note 12 4G', '2023-03-30', NULL, NULL, NULL),
(865, 'Xiaomi', 'Redmi Note 12 Pro 4G', '2023-04-11', NULL, NULL, NULL),
(866, 'Xiaomi', 'Redmi Note 12 Pro+', '2022-11-01', NULL, NULL, NULL),
(867, 'Xiaomi', 'Redmi Note 12S', '2023-04-26', NULL, NULL, NULL),
(868, 'Xiaomi', 'Redmi Note 13 4G', '2024-01-15', NULL, NULL, NULL),
(869, 'Xiaomi', 'Redmi Note 13 Pro 4G', '2024-01-15', NULL, NULL, NULL),
(870, 'Xiaomi', 'Redmi Note 13 Pro+', '2023-09-21', NULL, NULL, NULL),
(871, 'Xiaomi', 'Redmi Note 9', '2020-05-12', NULL, NULL, NULL),
(872, 'Xiaomi', 'Redmi Note 9 Pro', '2020-05-05', NULL, NULL, NULL),
(873, 'Xiaomi', 'Redmi Note 9S', '2020-04-30', NULL, NULL, NULL),
(874, 'Xiaomi', 'Redmi Note 9T', '2021-01-18', NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `repair_information`
--

DROP TABLE IF EXISTS `repair_information`;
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

DROP TABLE IF EXISTS `users`;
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
-- Structure for view `listing_scores` exported as a table
--
DROP TABLE IF EXISTS `listing_scores`;
CREATE TABLE`listing_scores`(
    `listing_id` int(10) unsigned NOT NULL DEFAULT '0',
    `battery_pts` decimal(3,0) NOT NULL DEFAULT '0',
    `condition_pts` decimal(9,1) DEFAULT NULL,
    `packaging_pts` int(3) NOT NULL DEFAULT '0',
    `charger_pts` int(3) NOT NULL DEFAULT '0',
    `total_pts` decimal(12,0) DEFAULT NULL
);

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
  MODIFY `model_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=875;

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
SET FOREIGN_KEY_CHECKS=1;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
