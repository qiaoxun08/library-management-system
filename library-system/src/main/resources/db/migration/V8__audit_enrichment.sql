-- Audit enrichment for request correlation and outcome tracking.

ALTER TABLE operation_log
    ADD COLUMN request_id VARCHAR(64),
    ADD COLUMN result VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN target_type VARCHAR(50),
    ADD COLUMN target_id VARCHAR(64),
    ADD COLUMN before_state TEXT,
    ADD COLUMN after_state TEXT,
    ADD COLUMN error_message VARCHAR(500);

CREATE INDEX idx_oplog_request_id ON operation_log (request_id);
CREATE INDEX idx_oplog_result ON operation_log (result);
