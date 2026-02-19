-- dbdiagram에서 export 한 sql 파일 (참고용)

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

CREATE TABLE `teams` (
  `team_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `team_name` varchar(255) NOT NULL,
  `is_active` boolean DEFAULT true,
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `customers` (
  `customer_id` bigint PRIMARY KEY AUTO_INCREMENT COMMENT '고객 고유 ID',
  `name` varchar(255) NOT NULL COMMENT '고객명',
  `grade` ENUM ('일반', '실버', '골드', '다이아몬드', 'VIP', 'VVIP') DEFAULT 'BRONZE' COMMENT '고객 등급',
  `gender` ENUM ('MALE', 'FEMALE', 'OTHER', 'UNKNOWN') DEFAULT 'UNKNOWN' COMMENT '성별',
  `age` int COMMENT '나이',
  `total_consult_count` int DEFAULT 0 COMMENT '누적 상담 횟수',
  `last_consulted_at` timestamp COMMENT '마지막 상담 일시',
  `phone_hash` varchar(255) UNIQUE NOT NULL COMMENT '전화번호 검색용 해시',
  `phone_cipher` varchar(255) COMMENT '암호화된 전화번호 원문',
  `phone_mask` varchar(255) COMMENT '전화번호 마스킹',
  `address_hash` varchar(255) UNIQUE NOT NULL COMMENT '주소 검색용 해시',
  `address_cipher` varchar(255) COMMENT '암호화된 주소 원문',
  `address_mask` varchar(255) COMMENT '주소 마스킹',
  `created_at` timestamp NOT NULL DEFAULT (now()) COMMENT '생성 시각',
  `updated_at` timestamp NOT NULL DEFAULT (now()) COMMENT '수정 시각',
  `deleted_at` timestamp COMMENT 'soft delete 시각'
);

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

CREATE TABLE `customer_plans` (
  `customer_plan_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `customer_id` bigint,
  `plan_id` bigint,
  `device_id` bigint COMMENT '사용 중인 단말기 정보',
  `device_serial_number` varchar(100) COMMENT '기기 일련번호/IMEI',
  `start_date` date NOT NULL,
  `end_date` date,
  `status` varchar(20) COMMENT 'ACTIVE, CHANGED, CANCELLED',
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `addons` (
  `addon_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `addon_name` varchar(100) NOT NULL,
  `addon_category` varchar(50) COMMENT '부가서비스 카테고리 (미디어, 로밍 등)',
  `monthly_fee` int NOT NULL DEFAULT 0,
  `is_active` boolean DEFAULT true,
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `customer_addons` (
  `customer_addon_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `customer_id` bigint,
  `addon_id` bigint,
  `device_id` bigint COMMENT '부가서비스가 적용된 단말기',
  `start_date` date NOT NULL,
  `end_date` date,
  `status` varchar(20) COMMENT 'ACTIVE, CANCELLED',
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `customer_micro_payments` (
  `payment_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `customer_id` bigint,
  `device_id` bigint COMMENT '결제가 발생한 단말기',
  `amount` int NOT NULL,
  `merchant_name` varchar(200) NOT NULL COMMENT '결제처 (예: 구글플레이, 콘텐츠)',
  `payment_type` varchar(50) COMMENT 'APP, CONTENT, GAME',
  `payment_date` timestamp NOT NULL,
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `devices` (
  `device_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `model_name` varchar(100) NOT NULL COMMENT '모델명 (예: iPhone 15 Pro)',
  `model_code` varchar(50) UNIQUE NOT NULL COMMENT '모델 코드 (예: A3102)',
  `manufacturer` varchar(50) COMMENT '제조사 (Apple, Samsung 등)',
  `launch_price` int COMMENT '출고가',
  `is_active` boolean DEFAULT true,
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `consultations` (
  `consultation_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `customer_id` bigint,
  `agent_id` bigint,
  `channel_code` ENUM ('CALL', 'CHAT', 'APP', 'STORE', 'ETC') NOT NULL,
  `category_code` ENUM ('BILLING', 'ROAMING', 'DEVICE', 'CANCEL', 'TECH_SUPPORT', 'ETC') NOT NULL COMMENT '상담 대분류',
  `issue_type_id` bigint COMMENT '상담 소분류 (FK 참조)',
  `status_code` ENUM ('IN_PROGRESS', 'DONE', 'CANCELED') NOT NULL,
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

CREATE TABLE `consultation_messages` (
  `message_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `consultation_id` bigint,
  `sender_type` ENUM ('CUSTOMER', 'AGENT', 'SYSTEM'),
  `content` text NOT NULL,
  `message_seq` int,
  `sent_at` timestamp DEFAULT (now())
);

CREATE TABLE `consultation_events` (
  `event_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `consultation_id` bigint,
  `event_type` ENUM ('ASSIGNED', 'TRANSFER', 'HOLD', 'CLOSED'),
  `actor_id` bigint,
  `payload` json,
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `consultation_records` (
  `record_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `consultation_id` bigint UNIQUE,
  `customer_request` text,
  `agent_action` text,
  `summary_text` text NOT NULL,
  `finalized_by` bigint,
  `finalized_at` timestamp,
  `created_at` timestamp DEFAULT (now()),
  `updated_at` timestamp DEFAULT (now())
);

CREATE TABLE `issue_types` (
  `issue_type_id` bigint PRIMARY KEY AUTO_INCREMENT COMMENT '소분류 고유 ID',
  `category_code` ENUM ('BILLING', 'ROAMING', 'DEVICE', 'CANCEL', 'TECH_SUPPORT', 'ETC') NOT NULL COMMENT '부모 대분류와 연결',
  `issue_type_name` varchar(255) NOT NULL COMMENT '소분류 명칭 (예: 요금 과다 청구)',
  `is_active` boolean DEFAULT true COMMENT '사용 여부',
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `knowledge_base` (
  `kb_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `category` varchar(255) COMMENT '요금제, 결제, 해지 등',
  `request` text,
  `answer` text,
  `hit_count` bigint DEFAULT 0,
  `last_hit_at` timestamp,
  `created_at` timestamp DEFAULT (now()),
  `updated_at` timestamp DEFAULT (now())
);

CREATE TABLE `kb_history` (
  `history_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `kb_id` bigint,
  `hit_count_snapshot` bigint,
  `recorded_at` timestamp DEFAULT (now())
);

CREATE TABLE `issue_alerts` (
  `alert_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `kb_id` bigint,
  `spike_rate` float NOT NULL,
  `alert_level` ENUM ('LOW', 'MID', 'HIGH', 'CRITICAL') NOT NULL,
  `is_posted` boolean NOT NULL DEFAULT false,
  `created_at` timestamp DEFAULT (now())
);

CREATE TABLE `consultation_search_sync` (
  `doc_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `consultation_id` bigint UNIQUE,
  `index_alias` varchar(255) DEFAULT 'consultations_search',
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

CREATE TABLE `keywords` (
  `keyword_id` bigint PRIMARY KEY AUTO_INCREMENT,
  `keyword_name` varchar(255) UNIQUE
);

CREATE TABLE `record_keywords` (
  `record_id` bigint,
  `keyword_id` bigint,
  `source_code` ENUM ('MANUAL', 'LLM', 'RULE_BASED') DEFAULT 'MANUAL' COMMENT '태그 생성 출처',
  `weight` float DEFAULT 1
);

ALTER TABLE `users` ADD FOREIGN KEY (`team_id`) REFERENCES `teams` (`team_id`);

ALTER TABLE `customer_plans` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);

ALTER TABLE `customer_plans` ADD FOREIGN KEY (`plan_id`) REFERENCES `plans` (`plan_id`);

ALTER TABLE `customer_plans` ADD FOREIGN KEY (`device_id`) REFERENCES `devices` (`device_id`);

ALTER TABLE `customer_addons` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);

ALTER TABLE `customer_addons` ADD FOREIGN KEY (`addon_id`) REFERENCES `addons` (`addon_id`);

ALTER TABLE `customer_addons` ADD FOREIGN KEY (`device_id`) REFERENCES `devices` (`device_id`);

ALTER TABLE `customer_micro_payments` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);

ALTER TABLE `customer_micro_payments` ADD FOREIGN KEY (`device_id`) REFERENCES `devices` (`device_id`);

ALTER TABLE `consultations` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);

ALTER TABLE `consultations` ADD FOREIGN KEY (`agent_id`) REFERENCES `users` (`user_id`);

ALTER TABLE `consultations` ADD FOREIGN KEY (`issue_type_id`) REFERENCES `issue_types` (`issue_type_id`);

ALTER TABLE `consultations` ADD FOREIGN KEY (`parent_consultation_id`) REFERENCES `consultations` (`consultation_id`);

ALTER TABLE `consultation_messages` ADD FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`);

ALTER TABLE `consultation_events` ADD FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`);

ALTER TABLE `consultation_events` ADD FOREIGN KEY (`actor_id`) REFERENCES `users` (`user_id`);

ALTER TABLE `consultation_records` ADD FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`);

ALTER TABLE `consultation_records` ADD FOREIGN KEY (`finalized_by`) REFERENCES `users` (`user_id`);

ALTER TABLE `kb_history` ADD FOREIGN KEY (`kb_id`) REFERENCES `knowledge_base` (`kb_id`);

ALTER TABLE `issue_alerts` ADD FOREIGN KEY (`kb_id`) REFERENCES `knowledge_base` (`kb_id`);

ALTER TABLE `consultation_search_sync` ADD FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`consultation_id`);

ALTER TABLE `kb_search_sync` ADD FOREIGN KEY (`kb_id`) REFERENCES `knowledge_base` (`kb_id`);

ALTER TABLE `record_keywords` ADD FOREIGN KEY (`record_id`) REFERENCES `consultation_records` (`record_id`);

ALTER TABLE `record_keywords` ADD FOREIGN KEY (`keyword_id`) REFERENCES `keywords` (`keyword_id`);
