-- Finance: Expense categories, Expenses, Recurring expenses

CREATE TABLE expense_categories (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    name          VARCHAR(150) NOT NULL,
    description   VARCHAR(500),
    expense_type  VARCHAR(20) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    DATETIME(6) NOT NULL,
    updated_at    DATETIME(6) NOT NULL
);

CREATE TABLE recurring_expenses (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id     BIGINT NOT NULL,
    description     VARCHAR(500) NOT NULL,
    amount          DECIMAL(15,2) NOT NULL,
    frequency       VARCHAR(20) NOT NULL,
    start_date      DATE NOT NULL,
    end_date        DATE,
    next_due_date   DATE,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_by      BIGINT,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL,
    CONSTRAINT fk_re_category FOREIGN KEY (category_id) REFERENCES expense_categories(id)
);

CREATE TABLE expenses (
    id                     BIGINT PRIMARY KEY AUTO_INCREMENT,
    expense_number         VARCHAR(50) NOT NULL UNIQUE,
    category_id            BIGINT NOT NULL,
    description            VARCHAR(500) NOT NULL,
    amount                 DECIMAL(15,2) NOT NULL,
    expense_date           DATE NOT NULL,
    due_date               DATE,
    status                 VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_method         VARCHAR(30),
    payment_date           DATETIME(6),
    recurring_expense_id   BIGINT,
    notes                  TEXT,
    created_by             BIGINT,
    updated_by             BIGINT,
    created_at             DATETIME(6) NOT NULL,
    updated_at             DATETIME(6) NOT NULL,
    INDEX idx_expenses_date (expense_date),
    CONSTRAINT fk_exp_category FOREIGN KEY (category_id) REFERENCES expense_categories(id)
);
