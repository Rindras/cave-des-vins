-- Business settings

CREATE TABLE business_settings (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    setting_key    VARCHAR(100) NOT NULL UNIQUE,
    setting_value  TEXT,
    description    VARCHAR(500),
    created_by     BIGINT,
    updated_by     BIGINT,
    created_at     DATETIME(6) NOT NULL,
    updated_at     DATETIME(6) NOT NULL
);
