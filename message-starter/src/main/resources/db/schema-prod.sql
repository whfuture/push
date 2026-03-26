CREATE TABLE IF NOT EXISTS t_campaign (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    campaign_no VARCHAR(64) NOT NULL,
    channel_type VARCHAR(32) NOT NULL,
    title VARCHAR(255) NULL,
    body TEXT NOT NULL,
    total_target_count BIGINT NOT NULL,
    shard_size INT NOT NULL,
    total_shard_count INT NOT NULL,
    dispatched_shard_count INT NOT NULL DEFAULT 0,
    success_count BIGINT NOT NULL DEFAULT 0,
    failure_count BIGINT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL,
    scheduled_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_campaign_no (campaign_no),
    KEY idx_campaign_status_created (status, created_at),
    KEY idx_campaign_status_scheduled (status, scheduled_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_dispatch_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    campaign_id BIGINT NOT NULL,
    shard_no INT NOT NULL,
    start_offset BIGINT NOT NULL,
    batch_size INT NOT NULL,
    status VARCHAR(32) NOT NULL,
    retry_count INT NOT NULL DEFAULT 0,
    last_error VARCHAR(512) NULL,
    next_retry_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_campaign_shard (campaign_id, shard_no),
    KEY idx_task_status_retry (status, next_retry_at),
    KEY idx_task_campaign_status (campaign_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS t_outbox_event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_key VARCHAR(64) NOT NULL,
    topic VARCHAR(128) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    retry_count INT NOT NULL DEFAULT 0,
    next_retry_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    published_at DATETIME NULL,
    UNIQUE KEY uk_event_key (event_key),
    KEY idx_outbox_status_retry (status, next_retry_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
