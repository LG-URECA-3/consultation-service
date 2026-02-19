-- Flyway migration: plans (no dependencies)
CREATE TABLE `plans` (
  `plan_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `plan_name` varchar(100) NOT NULL,
  `plan_category` varchar(50) COMMENT '요금제 카테고리 (5G, LTE, 인터넷 등)',
  `plan_type` varchar(50) COMMENT '요금제 세부 타입',
  `monthly_fee` int NOT NULL DEFAULT 0 COMMENT '월 기본료',
  `data_limit` varchar(50) COMMENT '데이터 기본 제공량',
  `voice_limit` varchar(50) COMMENT '음성 기본 제공량',
  `is_active` boolean DEFAULT true,
  `created_at` timestamp DEFAULT (now())
);
