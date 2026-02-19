-- Flyway migration: issue_types (no dependencies)
CREATE TABLE `issue_types` (
  `issue_type_id` bigint PRIMARY KEY AUTO_INCREMENT COMMENT '소분류 고유 ID',
  `category_code` ENUM ('BILLING', 'ROAMING', 'DEVICE', 'CANCEL', 'TECH_SUPPORT', 'ETC') NOT NULL COMMENT '부모 대분류와 연결',
  `issue_type_name` varchar(255) NOT NULL COMMENT '소분류 명칭 (예: 요금 과다 청구)',
  `is_active` boolean DEFAULT true COMMENT '사용 여부',
  `created_at` timestamp DEFAULT (now())
);
