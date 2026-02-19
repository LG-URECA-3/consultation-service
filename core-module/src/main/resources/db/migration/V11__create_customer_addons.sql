-- Flyway migration: customer_addons (depends on customers, addons, devices)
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

ALTER TABLE `customer_addons` ADD FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`);
ALTER TABLE `customer_addons` ADD FOREIGN KEY (`addon_id`) REFERENCES `addons` (`addon_id`);
ALTER TABLE `customer_addons` ADD FOREIGN KEY (`device_id`) REFERENCES `devices` (`device_id`);
