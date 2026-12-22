-- Partnership: Partners, contributions, profit distributions

CREATE TABLE partners (
    id                   BIGINT PRIMARY KEY AUTO_INCREMENT,
    name                 VARCHAR(255) NOT NULL,
    contact_information  VARCHAR(500),
    ownership_percentage DECIMAL(5,2) NOT NULL,
    active               BOOLEAN NOT NULL DEFAULT TRUE,
    created_at           DATETIME(6) NOT NULL,
    updated_at           DATETIME(6) NOT NULL
);

CREATE TABLE partner_contributions (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    partner_id        BIGINT NOT NULL,
    amount            DECIMAL(15,2) NOT NULL,
    contribution_date DATE NOT NULL,
    contribution_type VARCHAR(30) NOT NULL,
    payment_method    VARCHAR(30),
    reference         VARCHAR(255),
    created_by        BIGINT,
    created_at        DATETIME(6) NOT NULL,
    updated_at        DATETIME(6) NOT NULL,
    CONSTRAINT fk_pc_partner FOREIGN KEY (partner_id) REFERENCES partners(id)
);

CREATE TABLE profit_distributions (
    id                        BIGINT PRIMARY KEY AUTO_INCREMENT,
    period_start              DATE NOT NULL,
    period_end                DATE NOT NULL,
    net_distributable_profit  DECIMAL(15,2) NOT NULL,
    reinvestment_percentage   DECIMAL(5,2) NOT NULL,
    distribution_percentage   DECIMAL(5,2) NOT NULL,
    total_reinvestment        DECIMAL(15,2),
    total_distribution        DECIMAL(15,2),
    status                    VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    approved_by               BIGINT,
    approved_at               DATETIME(6),
    created_at                DATETIME(6) NOT NULL,
    updated_at                DATETIME(6) NOT NULL
);

CREATE TABLE profit_distribution_items (
    id                       BIGINT PRIMARY KEY AUTO_INCREMENT,
    profit_distribution_id   BIGINT NOT NULL,
    partner_id               BIGINT NOT NULL,
    ownership_percentage     DECIMAL(5,2) NOT NULL,
    amount                   DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_pdi_distribution FOREIGN KEY (profit_distribution_id) REFERENCES profit_distributions(id) ON DELETE CASCADE,
    CONSTRAINT fk_pdi_partner      FOREIGN KEY (partner_id)              REFERENCES partners(id)
);
