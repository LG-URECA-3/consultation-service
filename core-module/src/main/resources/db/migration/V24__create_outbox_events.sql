CREATE TABLE outbox_events (
                               outbox_id BIGINT NOT NULL AUTO_INCREMENT,
                               aggregate_type VARCHAR(50) NOT NULL COMMENT '예: CONSULTATION',
                               aggregate_id BIGINT NOT NULL COMMENT '예: consultation_id',
                               event_type VARCHAR(100) NOT NULL COMMENT '예: CONSULTATION_COMPLETED',
                               payload JSON NOT NULL,
                               status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, PUBLISHED, FAILED',
                               retry_count INT NOT NULL DEFAULT 0,
                               last_error TEXT NULL,
                               created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
                               published_at TIMESTAMP NULL DEFAULT NULL,
                               PRIMARY KEY (outbox_id),
                               KEY idx_outbox_status_created_at (status, created_at),
                               KEY idx_outbox_aggregate (aggregate_type, aggregate_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;