-- Flyway migration: consultation_events (depends on consultations, users)
CREATE TABLE `consultation_events` (
  `event_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `consultation_id` bigint,
  `event_type` ENUM ('ASSIGNED', 'TRANSFER', 'HOLD', 'CLOSED'),
  `actor_id` bigint,
  `payload` json,
  `created_at` timestamp DEFAULT (now())
);

ALTER TABLE `consultation_events` ADD FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`);
ALTER TABLE `consultation_events` ADD FOREIGN KEY (`actor_id`) REFERENCES `users` (`user_id`);
