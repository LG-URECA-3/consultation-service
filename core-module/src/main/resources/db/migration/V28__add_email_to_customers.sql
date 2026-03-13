ALTER TABLE `customers`
ADD COLUMN `email_hash` varchar(255) UNIQUE COMMENT '이메일 검색용 해시',
ADD COLUMN `email_cipher` varchar(255) COMMENT '암호화된 이메일 원문',
ADD COLUMN `email_mask` varchar(255) COMMENT '이메일 마스킹';

-- customer_id 1~8 이메일 데이터 반영
UPDATE `customers`
SET
  `email_hash` = SHA2('lyh2842@naver.com', 256),
  `email_cipher` = 'lyh2842@naver.com',
  `email_mask` = 'lyh****@naver.com'
WHERE `customer_id` = 1;

UPDATE `customers`
SET
  `email_hash` = SHA2('pcs5176@gmail.com', 256),
  `email_cipher` = 'pcs5176@gmail.com',
  `email_mask` = 'pcs****@gmail.com'
WHERE `customer_id` = 2;

UPDATE `customers`
SET
  `email_hash` = SHA2('cdh9031@hanmail.net', 256),
  `email_cipher` = 'cdh9031@hanmail.net',
  `email_mask` = 'cdh****@hanmail.net'
WHERE `customer_id` = 3;

UPDATE `customers`
SET
  `email_hash` = SHA2('jsa4418@gmail.com', 256),
  `email_cipher` = 'jsa4418@gmail.com',
  `email_mask` = 'jsa****@gmail.com'
WHERE `customer_id` = 4;

UPDATE `customers`
SET
  `email_hash` = SHA2('jms7625@naver.com', 256),
  `email_cipher` = 'jms7625@naver.com',
  `email_mask` = 'jms****@naver.com'
WHERE `customer_id` = 5;

UPDATE `customers`
SET
  `email_hash` = SHA2('hsy1384@hanmail.net', 256),
  `email_cipher` = 'hsy1384@hanmail.net',
  `email_mask` = 'hsy****@hanmail.net'
WHERE `customer_id` = 6;

UPDATE `customers`
SET
  `email_hash` = SHA2('ims6552@gmail.com', 256),
  `email_cipher` = 'ims6552@gmail.com',
  `email_mask` = 'ims****@gmail.com'
WHERE `customer_id` = 7;

UPDATE `customers`
SET
  `email_hash` = SHA2('khn2973@naver.com', 256),
  `email_cipher` = 'khn2973@naver.com',
  `email_mask` = 'khn****@naver.com'
WHERE `customer_id` = 8;