-- Flyway migration: users (depends on teams)
CREATE TABLE `users` (
  `user_id` bigint PRIMARY KEY AUTO_INCREMENT COMMENT '사용자 고유 ID',
  `email` varchar(255) UNIQUE NOT NULL COMMENT '로그인용 이메일',
  `name` varchar(255) NOT NULL COMMENT '사용자 표시명',
  `role_code` ENUM ('AGENT', 'SUPERVISOR', 'ADMIN') NOT NULL COMMENT '권한/역할',
  `team_id` bigint COMMENT '소속 팀',
  `is_active` boolean NOT NULL DEFAULT true COMMENT '계정 활성 여부',
  `created_at` timestamp NOT NULL DEFAULT (now()) COMMENT '생성 시각',
  `updated_at` timestamp NOT NULL DEFAULT (now()) COMMENT '마지막 변경 시각',
  `deleted_at` timestamp COMMENT 'soft delete 시각'
);

ALTER TABLE `users` ADD FOREIGN KEY (`team_id`) REFERENCES `teams` (`team_id`);
