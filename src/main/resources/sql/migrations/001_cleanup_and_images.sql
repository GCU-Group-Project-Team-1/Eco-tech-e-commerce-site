-- Run this once on a phone_data database that was imported BEFORE the Spring Boot cleanup.
-- (A fresh import of ../phone_data.sql already matches this, so it doesn't need it.)
--
-- 1. Removes the leftovers the old website/EcoTechServer.java added to the database
--    when it started up. The Spring Boot app doesn't use any of them.
-- 2. Adds phone_model.image_url so each phone model can have a photo.
--
-- Safe to run more than once (MariaDB IF EXISTS / IF NOT EXISTS).

ALTER TABLE `phone_listing`
  DROP COLUMN IF EXISTS `listing_type`,
  DROP COLUMN IF EXISTS `image_url`,
  DROP COLUMN IF EXISTS `country_of_manufacture`,
  DROP COLUMN IF EXISTS `is_refurbished`,
  DROP COLUMN IF EXISTS `carbon_footprint`,
  DROP COLUMN IF EXISTS `recycled_content_pct`,
  DROP COLUMN IF EXISTS `repairability_score`,
  DROP COLUMN IF EXISTS `sustainability_grade`,
  DROP COLUMN IF EXISTS `start_price`,
  DROP COLUMN IF EXISTS `buy_now_price`,
  DROP COLUMN IF EXISTS `end_date`,
  DROP COLUMN IF EXISTS `component_origin`;

-- orders and bids from the old site (bidding is removed, buying just marks a listing sold)
DROP TABLE IF EXISTS `web_orders`;
DROP TABLE IF EXISTS `web_bids`;

ALTER TABLE `phone_model`
  ADD COLUMN IF NOT EXISTS `image_url` varchar(500) DEFAULT NULL COMMENT 'stock photo of the model, shown on listings';
