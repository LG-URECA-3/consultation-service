-- Flyway migration: kb_search_sync (depends on knowledge_base)
CREATE TABLE `kb_search_sync` (
  `doc_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `kb_id` bigint UNIQUE,
  `index_alias` varchar(255) DEFAULT 'kb_search',
  `es_doc_id` varchar(255) NOT NULL,
  `index_status` ENUM ('PENDING', 'INDEXING', 'INDEXED', 'FAILED') DEFAULT 'PENDING',
  `source_updated_at` timestamp NOT NULL,
  `last_indexed_at` timestamp,
  `last_attempt_at` timestamp,
  `retry_count` int DEFAULT 0,
  `last_error` text,
  `created_at` timestamp DEFAULT (now()),
  `updated_at` timestamp DEFAULT (now())
);

ALTER TABLE `kb_search_sync` ADD FOREIGN KEY (`kb_id`) REFERENCES `knowledge_base` (`kb_id`);
