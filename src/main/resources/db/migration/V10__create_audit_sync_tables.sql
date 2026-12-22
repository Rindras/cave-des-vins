-- Audit logs, Sync operations, Devices

CREATE TABLE audit_logs (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    operation_uuid    VARCHAR(36),
    user_id           BIGINT,
    device_id         VARCHAR(36),
    action            VARCHAR(50) NOT NULL,
    entity_type       VARCHAR(100),
    entity_id         BIGINT,
    old_value         TEXT,
    new_value         TEXT,
    description       VARCHAR(500),
    client_timestamp  DATETIME(6),
    server_timestamp  DATETIME(6) NOT NULL,
    ip_address        VARCHAR(50),
    correlation_id    VARCHAR(36),
    INDEX idx_al_user_id    (user_id),
    INDEX idx_al_server_ts  (server_timestamp),
    INDEX idx_al_op_uuid    (operation_uuid)
);

CREATE TABLE devices (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_uuid     VARCHAR(36) NOT NULL UNIQUE,
    name            VARCHAR(150),
    user_id         BIGINT,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    registered_at   DATETIME(6),
    revoked_at      DATETIME(6),
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL
);

CREATE TABLE sync_operations (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    operation_uuid   VARCHAR(36) NOT NULL UNIQUE,
    device_id        VARCHAR(36) NOT NULL,
    user_id          BIGINT,
    operation_type   VARCHAR(30) NOT NULL,
    entity_type      VARCHAR(100),
    entity_id        VARCHAR(36),
    payload          LONGTEXT,
    status           VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    error_message    TEXT,
    client_timestamp DATETIME(6),
    received_at      DATETIME(6) NOT NULL,
    processed_at     DATETIME(6),
    server_entity_id BIGINT,
    INDEX idx_sync_op_uuid   (operation_uuid),
    INDEX idx_sync_device_id (device_id)
);
