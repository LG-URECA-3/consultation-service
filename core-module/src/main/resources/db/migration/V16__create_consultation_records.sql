-- Flyway migration: consultation_records (depends on consultations, users)
CREATE TABLE `consultation_records` (
  `record_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `consultation_id` bigint UNIQUE,
  `customer_request` text,
  `agent_action` text,
  `summary_text` text NOT NULL,
  `finalized_by` bigint,
  `finalized_at` timestamp,
  `created_at` timestamp DEFAULT (now()),
  `updated_at` timestamp DEFAULT (now())
);

ALTER TABLE `consultation_records` ADD FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`);
ALTER TABLE `consultation_records` ADD FOREIGN KEY (`finalized_by`) REFERENCES `users` (`user_id`);
