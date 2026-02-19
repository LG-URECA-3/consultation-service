-- Flyway migration: consultation_messages (depends on consultations)
CREATE TABLE `consultation_messages` (
  `message_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `consultation_id` bigint,
  `sender_type` ENUM ('CUSTOMER', 'AGENT', 'SYSTEM'),
  `content` text NOT NULL,
  `message_seq` int,
  `sent_at` timestamp DEFAULT (now())
);

ALTER TABLE `consultation_messages` ADD FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`);
