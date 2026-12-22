-- Employees

CREATE TABLE employees (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    first_name         VARCHAR(100) NOT NULL,
    last_name          VARCHAR(100) NOT NULL,
    phone              VARCHAR(50),
    email              VARCHAR(255),
    address            VARCHAR(500),
    hire_date          DATE,
    termination_date   DATE,
    employment_status  VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    notes              TEXT,
    created_by         BIGINT,
    updated_by         BIGINT,
    created_at         DATETIME(6) NOT NULL,
    updated_at         DATETIME(6) NOT NULL
);
