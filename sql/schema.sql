-- Fresh install (also used by the automated tests).
CREATE TABLE events (
    event_id    INT AUTO_INCREMENT PRIMARY KEY,
    event_name  VARCHAR(150) NOT NULL,
    event_date  DATE NOT NULL,
    venue       VARCHAR(150) NOT NULL,
    description TEXT,
    capacity    INT NULL                 -- NULL means unlimited seats
);
CREATE TABLE student_registrations (
    registration_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_name      VARCHAR(100) NOT NULL,
    roll_number       VARCHAR(50) NOT NULL,
    email             VARCHAR(150) NOT NULL,
    event_name        VARCHAR(150) NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    event_id          INT NULL,
    status            VARCHAR(12) NOT NULL DEFAULT 'CONFIRMED',
    ticket_code       VARCHAR(32) NULL UNIQUE,
    checked_in_at     TIMESTAMP NULL
);
CREATE INDEX idx_reg_event ON student_registrations (event_id, status);
