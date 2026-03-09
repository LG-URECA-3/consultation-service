-- 1. kb_id 바로 뒤에 es_doc_id 컬럼 추가
ALTER TABLE `knowledge_base`
    ADD COLUMN `es_doc_id` VARCHAR(55) AFTER `kb_id`;

-- 2. category 컬럼의 이름을 product_line_code로 변경
ALTER TABLE `knowledge_base`
    CHANGE COLUMN `category` `product_line_code` VARCHAR(255);