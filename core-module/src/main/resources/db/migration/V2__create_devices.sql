-- Flyway migration: devices (no dependencies)
CREATE TABLE `devices` (
  `device_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `model_name` varchar(100) NOT NULL COMMENT '모델명 (예: iPhone 15 Pro)',
  `model_code` varchar(50) UNIQUE NOT NULL COMMENT '모델 코드 (예: A3102)',
  `manufacturer` varchar(50) COMMENT '제조사 (Apple, Samsung 등)',
  `launch_price` int COMMENT '출고가',
  `is_active` boolean DEFAULT true,
  `created_at` timestamp DEFAULT (now())
);
