-- Flyway migration: issue_types (no dependencies)
-- 이슈 분류 체계: 대분류(category_code) + 소분류(issue_type_name). 상담(consultations)은 issue_type_id로 참조.
CREATE TABLE `issue_types` (
  `issue_type_id` bigint PRIMARY KEY AUTO_INCREMENT COMMENT '이슈 소분류 고유 ID',
  `category_code` ENUM ('BILLING', 'SUBSCRIPTION', 'ROAMING', 'TECH_SUPPORT', 'INSTALLATION', 'ADDON', 'CONTENT', 'ETC') NOT NULL COMMENT '이슈 대분류',
  `issue_type_name` varchar(255) NOT NULL COMMENT '이슈 소분류 명칭 (예: 요금 과다 청구)',
  `is_active` boolean DEFAULT true COMMENT '사용 여부',
  `created_at` timestamp DEFAULT (now())
);
