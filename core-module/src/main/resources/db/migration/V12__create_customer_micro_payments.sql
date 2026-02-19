-- Flyway migration: customer_micro_payments (depends on customers, devices)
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

ALTER TABLE `customer_micro_payments` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);
ALTER TABLE `customer_micro_payments` ADD FOREIGN KEY (`device_id`) REFERENCES `devices` (`device_id`);
