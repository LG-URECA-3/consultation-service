-- Flyway migration: consultation_tendency (depends on consultation, customer)
CREATE TABLE `consultation_tendency` (
  `consultation_id` bigint NOT NULL,
  `customer_id` bigint NOT NULL,
  `analysis_status` enum('ANALYZABLE','NOT_ANALYZABLE') NOT NULL,
  `price_sensitivity` enum('HIGH','MID','LOW') DEFAULT NULL,
  `decision_style` enum('CAUTIOUS','IMPULSIVE','INFO_SEEKING') DEFAULT NULL,
  `anxiety_level` enum('HIGH','MID','LOW') DEFAULT NULL,
  `sentiment_label` enum('NEGATIVE','NEUTRAL','POSITIVE') DEFAULT NULL,
  `core_need` varchar(255) DEFAULT NULL,
  `complaint_type` varchar(100) DEFAULT NULL,
  `consultation_summary` varchar(255) DEFAULT NULL,
  `recommended_strategy` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `sentiment_score` double DEFAULT NULL,
  `personality_vector` json DEFAULT NULL,
  PRIMARY KEY (`consultation_id`),
  KEY `customer_id` (`customer_id`),
  CONSTRAINT `consultation_tendency_ibfk_1` FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`) ON DELETE CASCADE,
  CONSTRAINT `consultation_tendency_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci