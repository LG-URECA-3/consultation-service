-- Flyway migration: kb_history (depends on knowledge_base)
CREATE TABLE `kb_history` (
  `history_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `kb_id` bigint,
  `hit_count_snapshot` bigint,
  `recorded_at` timestamp DEFAULT (now())
);

ALTER TABLE `kb_history` ADD FOREIGN KEY (`kb_id`) REFERENCES `knowledge_base` (`kb_id`);
