-- Flyway migration: keywords (no dependencies)
CREATE TABLE `keywords` (
  `keyword_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `keyword_name` varchar(255) UNIQUE
);
