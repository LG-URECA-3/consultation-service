ALTER TABLE record_keywords
    ADD COLUMN id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY FIRST;

ALTER TABLE record_keywords
    ADD CONSTRAINT uk_record_keywords_record_keyword UNIQUE (record_id, keyword_id);