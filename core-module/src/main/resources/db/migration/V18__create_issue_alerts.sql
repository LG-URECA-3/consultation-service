-- Flyway migration: issue_alerts (depends on knowledge_base)
CREATE TABLE `issue_alerts` (
  `alert_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `kb_id` bigint,
  `spike_rate` float NOT NULL,
  `alert_level` ENUM ('LOW', 'MID', 'HIGH', 'CRITICAL') NOT NULL,
  `is_posted` boolean NOT NULL DEFAULT false,
  `created_at` timestamp DEFAULT (now())
);

ALTER TABLE `issue_alerts` ADD FOREIGN KEY (`kb_id`) REFERENCES `knowledge_base` (`kb_id`);
