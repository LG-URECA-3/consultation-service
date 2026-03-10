CREATE TABLE consultation_ai_processing (
        consultation_id BIGINT NOT NULL,
        processing_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
        retry_count INT NOT NULL DEFAULT 0,
        last_error TEXT NULL,
        requested_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
        started_at TIMESTAMP NULL DEFAULT NULL,
        completed_at TIMESTAMP NULL DEFAULT NULL,
        updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (consultation_id),
        CONSTRAINT fk_consultation_ai_processing_consultation
            FOREIGN KEY (consultation_id) REFERENCES consultations (consultation_id)
                ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;