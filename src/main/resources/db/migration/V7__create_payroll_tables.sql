-- Payroll: Salary records, Salary payments

CREATE TABLE salary_records (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id     BIGINT NOT NULL,
    base_salary     DECIMAL(15,2) NOT NULL,
    effective_from  DATE NOT NULL,
    effective_until DATE,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_by      BIGINT,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL,
    CONSTRAINT fk_sr_employee FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE salary_payments (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id      BIGINT NOT NULL,
    salary_record_id BIGINT NOT NULL,
    period_month     TINYINT NOT NULL,
    period_year      SMALLINT NOT NULL,
    base_amount      DECIMAL(15,2) NOT NULL,
    bonuses          DECIMAL(15,2) NOT NULL DEFAULT 0,
    deductions       DECIMAL(15,2) NOT NULL DEFAULT 0,
    net_amount       DECIMAL(15,2) NOT NULL,
    payment_date     DATE,
    status           VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_method   VARCHAR(30),
    notes            TEXT,
    created_by       BIGINT,
    created_at       DATETIME(6) NOT NULL,
    updated_at       DATETIME(6) NOT NULL,
    UNIQUE INDEX idx_sp_emp_period (employee_id, period_month, period_year),
    CONSTRAINT fk_sp_employee      FOREIGN KEY (employee_id)      REFERENCES employees(id),
    CONSTRAINT fk_sp_salary_record FOREIGN KEY (salary_record_id) REFERENCES salary_records(id)
);
