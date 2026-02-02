-- Employee schema: profile, leave, time log
CREATE SCHEMA IF NOT EXISTS employee_schema;

-- Employee profile (userId from auth service; profile picture only)
CREATE TABLE employee_schema.employees (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL UNIQUE,
    profile_picture_path VARCHAR(512),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Leave: EMPLOYEES only (interns cannot apply). Balance hard limit -3 days.
CREATE TABLE employee_schema.leave_requests (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL REFERENCES employee_schema.employees(id) ON DELETE CASCADE,
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    reason          VARCHAR(500),
    status          VARCHAR(50) NOT NULL,
    manager_approved_at TIMESTAMP,
    hr_approved_at  TIMESTAMP,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Leave balance per employee (hard limit -3 days)
CREATE TABLE employee_schema.leave_balances (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL REFERENCES employee_schema.employees(id) ON DELETE CASCADE,
    year            INT NOT NULL,
    balance_days    DECIMAL(5,2) NOT NULL,
    UNIQUE (employee_id, year)
);

-- Time log: max 3 hours per entry, one entry per day, cannot edit after approval
CREATE TABLE employee_schema.time_logs (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL REFERENCES employee_schema.employees(id) ON DELETE CASCADE,
    log_date        DATE NOT NULL,
    hours           DECIMAL(4,2) NOT NULL,
    description     VARCHAR(500),
    approved        BOOLEAN NOT NULL DEFAULT false,
    approved_at     TIMESTAMP,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (employee_id, log_date)
);

CREATE INDEX idx_leave_employee ON employee_schema.leave_requests(employee_id);
CREATE INDEX idx_leave_status ON employee_schema.leave_requests(status);
CREATE INDEX idx_time_log_employee ON employee_schema.time_logs(employee_id);
CREATE INDEX idx_time_log_date ON employee_schema.time_logs(log_date);
