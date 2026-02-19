-- Flyway migration: customers (no FK dependencies)
CREATE TABLE `customers` (
  `customer_id` bigint PRIMARY KEY AUTO_INCREMENT COMMENT '고객 고유 ID',
  `name` varchar(255) NOT NULL COMMENT '고객명',
  `grade` ENUM ('일반', '실버', '골드', '다이아몬드', 'VIP', 'VVIP') DEFAULT '일반' COMMENT '고객 등급',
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
