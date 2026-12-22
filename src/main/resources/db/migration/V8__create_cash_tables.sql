-- Cash: Cash registers, Sessions, Financial transactions

CREATE TABLE cash_registers (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(150) NOT NULL,
    register_type   VARCHAR(30) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL
);

CREATE TABLE cash_sessions (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    cash_register_id  BIGINT NOT NULL,
    opened_by         BIGINT NOT NULL,
    opening_balance   DECIMAL(15,2) NOT NULL,
    opened_at         DATETIME(6) NOT NULL,
    closing_balance   DECIMAL(15,2),
    expected_balance  DECIMAL(15,2),
    difference        DECIMAL(15,2),
    closed_by         BIGINT,
    closed_at         DATETIME(6),
    status            VARCHAR(10) NOT NULL DEFAULT 'OPEN',
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6) NOT NULL,
    CONSTRAINT fk_cs_register FOREIGN KEY (cash_register_id) REFERENCES cash_registers(id)
);

CREATE TABLE financial_transactions (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    operation_uuid    VARCHAR(36) UNIQUE,
    cash_register_id  BIGINT NOT NULL,
    transaction_type  VARCHAR(30) NOT NULL,
    amount            DECIMAL(15,2) NOT NULL,
    transaction_date  DATETIME(6) NOT NULL,
    reference_type    VARCHAR(50),
    reference_id      BIGINT,
    description       VARCHAR(500),
    user_id           BIGINT,
    created_at        DATETIME(6) NOT NULL,
    CONSTRAINT fk_ft_register FOREIGN KEY (cash_register_id) REFERENCES cash_registers(id)
);
