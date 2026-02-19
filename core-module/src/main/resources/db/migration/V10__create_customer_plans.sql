-- Flyway migration: customer_plans (depends on customers, plans, devices)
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

ALTER TABLE `customer_plans` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);
ALTER TABLE `customer_plans` ADD FOREIGN KEY (`plan_id`) REFERENCES `plans` (`plan_id`);
ALTER TABLE `customer_plans` ADD FOREIGN KEY (`device_id`) REFERENCES `devices` (`device_id`);
