-- Flyway migration: record_keywords (depends on consultation_records, keywords)
CREATE TABLE `record_keywords` (
  `record_id` bigint,
  `keyword_id` bigint,
  `source_code` ENUM ('MANUAL', 'LLM', 'RULE_BASED') DEFAULT 'MANUAL' COMMENT '태그 생성 출처',
  `weight` float DEFAULT 1
);

ALTER TABLE `record_keywords` ADD FOREIGN KEY (`record_id`) REFERENCES `consultation_records` (`record_id`);
ALTER TABLE `record_keywords` ADD FOREIGN KEY (`keyword_id`) REFERENCES `keywords` (`keyword_id`);
