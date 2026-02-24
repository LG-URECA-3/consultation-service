-- Flyway migration: consultations (depends on customers, users, issue_types)
-- 이슈 대·소분류는 issue_types 기준. consultations는 issue_type_id(FK)로 이슈 소분류 참조, 이슈 대분류는 issue_types.category_code로 조회.
CREATE TABLE `consultations` (
  `consultation_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `customer_id` bigint,
  `agent_id` bigint,
  `channel_code` ENUM ('CALL', 'CHAT', 'APP', 'STORE', 'ETC') NOT NULL,
  `product_line_code` ENUM ('MOBILE', 'INTERNET', 'IPTV', 'TELEPHONE', 'ETC') NOT NULL COMMENT '상담 대상(상품) 구분. 이슈 대·소분류는 issue_type_id로 조회',
  `issue_type_id` bigint COMMENT '이슈 소분류 FK. 이슈 대분류는 issue_types.category_code로 조회',
  `status_code` ENUM ('WAITING', 'IN_PROGRESS', 'DONE', 'CANCELED') NOT NULL,
  `final_result_code` ENUM ('DONE', 'FOLLOW_UP', 'TRANSFERRED', 'FAILED'),
  `priority_code` ENUM ('LOW', 'MID', 'HIGH') DEFAULT 'MID',
  `parent_consultation_id` bigint,
  `started_at` timestamp,
  `ended_at` timestamp,
  `view_count` int DEFAULT 0,
  `version` int DEFAULT 1,
  `created_at` timestamp DEFAULT (now()),
  `updated_at` timestamp DEFAULT (now())
);

ALTER TABLE `consultations` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);
ALTER TABLE `consultations` ADD FOREIGN KEY (`agent_id`) REFERENCES `users` (`user_id`);
ALTER TABLE `consultations` ADD FOREIGN KEY (`issue_type_id`) REFERENCES `issue_types` (`issue_type_id`);
ALTER TABLE `consultations` ADD FOREIGN KEY (`parent_consultation_id`) REFERENCES `consultations` (`consultation_id`);
