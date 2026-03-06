-- Flyway migration: knowledge_base (no dependencies)
CREATE TABLE `knowledge_base` (
  `kb_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `es_doc_id` varchar(55),
  `product_line_code` varchar(255),
  `request` text,
  `answer` text,
  `hit_count` bigint DEFAULT 0,
  `last_hit_at` timestamp,
  `created_at` timestamp DEFAULT (now()),
  `updated_at` timestamp DEFAULT (now())
);
