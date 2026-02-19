-- Flyway migration: knowledge_base (no dependencies)
CREATE TABLE `knowledge_base` (
  `kb_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `category` varchar(255) COMMENT '요금제, 결제, 해지 등',
  `request` text,
  `answer` text,
  `hit_count` bigint DEFAULT 0,
  `last_hit_at` timestamp,
  `created_at` timestamp DEFAULT (now()),
  `updated_at` timestamp DEFAULT (now())
);
