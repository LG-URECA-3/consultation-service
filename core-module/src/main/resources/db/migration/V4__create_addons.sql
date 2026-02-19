-- Flyway migration: addons (no dependencies)
CREATE TABLE `addons` (
  `addon_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `addon_name` varchar(100) NOT NULL,
  `addon_category` varchar(50) COMMENT '부가서비스 카테고리 (미디어, 로밍 등)',
  `monthly_fee` int NOT NULL DEFAULT 0,
  `is_active` boolean DEFAULT true,
  `created_at` timestamp DEFAULT (now())
);
