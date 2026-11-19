-- Run this once on your phone_data database (phpMyAdmin > phone_data > SQL tab, or the mysql console).
-- Adds the orders table that Stripe payments use. Safe to run more than once.
-- A fresh import of phone_data.sql does NOT include it yet, so paste this at the end of phone_data.sql too.
--
-- status:  pending       = sent to Stripe, waiting for payment
--          paid          = payment confirmed and the phone was marked sold
--          cancelled     = buyer backed out or the Stripe page expired
--          needs_refund  = paid, but someone else got the phone first (refund in the Stripe dashboard)

CREATE TABLE IF NOT EXISTS `orders` (
  `order_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT,
  `order_ref` varchar(36) NOT NULL,
  `listing_id` int(10) UNSIGNED NOT NULL,
  `buyer_id` int(10) UNSIGNED NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `status` enum('pending','paid','cancelled','needs_refund') NOT NULL DEFAULT 'pending',
  `first_name` varchar(60) NOT NULL,
  `last_name` varchar(60) NOT NULL,
  `address` varchar(255) NOT NULL,
  `town` varchar(100) NOT NULL,
  `postcode` varchar(20) NOT NULL,
  `email` varchar(255) NOT NULL,
  `stripe_session_id` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `paid_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uq_orders_ref` (`order_ref`),
  KEY `idx_orders_listing` (`listing_id`),
  KEY `idx_orders_buyer` (`buyer_id`),
  CONSTRAINT `fk_orders_listing` FOREIGN KEY (`listing_id`) REFERENCES `phone_listing` (`listing_id`),
  CONSTRAINT `fk_orders_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
