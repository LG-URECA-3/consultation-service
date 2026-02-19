-- Flyway migration: teams (no dependencies)
CREATE TABLE `teams` (
  `team_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `team_name` varchar(255) NOT NULL,
  `is_active` boolean DEFAULT true,
  `created_at` timestamp DEFAULT (now())
);
