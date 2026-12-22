-- Stock Movements, Stock Balances, Inventory

CREATE TABLE stock_balances (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id  BIGINT NOT NULL UNIQUE,
    quantity    DECIMAL(12,3) NOT NULL DEFAULT 0,
    version     BIGINT DEFAULT 0,
    updated_at  DATETIME(6),
    CONSTRAINT fk_sb_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE stock_movements (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    operation_uuid   VARCHAR(36) UNIQUE,
    product_id       BIGINT NOT NULL,
    movement_type    VARCHAR(30) NOT NULL,
    quantity         DECIMAL(12,3) NOT NULL,
    quantity_before  DECIMAL(12,3) NOT NULL,
    quantity_after   DECIMAL(12,3) NOT NULL,
    reference_type   VARCHAR(30),
    reference_id     BIGINT,
    reason           VARCHAR(500),
    user_id          BIGINT,
    device_id        VARCHAR(36),
    movement_date    DATETIME(6) NOT NULL,
    created_at       DATETIME(6) NOT NULL,
    INDEX idx_sm_product_id    (product_id),
    INDEX idx_sm_movement_date (movement_date),
    CONSTRAINT fk_sm_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE inventory_sessions (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    inventory_number   VARCHAR(50) NOT NULL UNIQUE,
    status             VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    started_at         DATETIME(6),
    completed_at       DATETIME(6),
    created_by         BIGINT,
    validated_by       BIGINT,
    notes              TEXT,
    created_at         DATETIME(6) NOT NULL,
    updated_at         DATETIME(6) NOT NULL
);

CREATE TABLE inventory_items (
    id                     BIGINT PRIMARY KEY AUTO_INCREMENT,
    inventory_session_id   BIGINT NOT NULL,
    product_id             BIGINT NOT NULL,
    theoretical_quantity   DECIMAL(12,3),
    counted_quantity       DECIMAL(12,3),
    difference             DECIMAL(12,3),
    notes                  VARCHAR(500),
    CONSTRAINT fk_ii_session FOREIGN KEY (inventory_session_id) REFERENCES inventory_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_ii_product FOREIGN KEY (product_id)           REFERENCES products(id)
);
