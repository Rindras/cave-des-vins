-- Sales, Sale Items, Payments

CREATE TABLE sales (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    sale_number         VARCHAR(50) NOT NULL UNIQUE,
    operation_uuid      VARCHAR(36) UNIQUE,
    device_id           VARCHAR(36),
    user_id             BIGINT NOT NULL,
    sale_date           DATETIME(6) NOT NULL,
    subtotal            DECIMAL(15,2) NOT NULL,
    discount_amount     DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_amount        DECIMAL(15,2) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    cancellation_reason VARCHAR(500),
    cancelled_by        BIGINT,
    notes               TEXT,
    version             BIGINT DEFAULT 0,
    created_at          DATETIME(6) NOT NULL,
    updated_at          DATETIME(6) NOT NULL,
    INDEX idx_sales_date    (sale_date),
    INDEX idx_sales_user_id (user_id),
    UNIQUE INDEX idx_sales_op_uuid (operation_uuid)
);

CREATE TABLE sale_items (
    id                     BIGINT PRIMARY KEY AUTO_INCREMENT,
    sale_id                BIGINT NOT NULL,
    product_id             BIGINT NOT NULL,
    product_name_snapshot  VARCHAR(255) NOT NULL,
    quantity               DECIMAL(12,3) NOT NULL,
    unit_price             DECIMAL(15,2) NOT NULL,
    purchase_cost_snapshot DECIMAL(15,2),
    discount_amount        DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_amount           DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_si_sale    FOREIGN KEY (sale_id)    REFERENCES sales(id) ON DELETE CASCADE,
    CONSTRAINT fk_si_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE payments (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    sale_id         BIGINT NOT NULL,
    payment_method  VARCHAR(30) NOT NULL,
    amount          DECIMAL(15,2) NOT NULL,
    payment_date    DATETIME(6) NOT NULL,
    reference       VARCHAR(255),
    status          VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    created_by      BIGINT,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL,
    CONSTRAINT fk_payment_sale FOREIGN KEY (sale_id) REFERENCES sales(id)
);
