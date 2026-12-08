-- Run ONCE on the existing live database BEFORE deploying this version.
-- It only adds columns: no existing row or column is removed.
ALTER TABLE events ADD COLUMN capacity INT NULL;

ALTER TABLE student_registrations
    ADD COLUMN event_id      INT NULL,
    ADD COLUMN status        VARCHAR(12) NOT NULL DEFAULT 'CONFIRMED',
    ADD COLUMN ticket_code   VARCHAR(32) NULL UNIQUE,
    ADD COLUMN checked_in_at TIMESTAMP NULL;

CREATE INDEX idx_reg_event ON student_registrations (event_id, status);

-- Link old registrations to their event and give them tickets.
UPDATE student_registrations r JOIN events e ON e.event_name = r.event_name
   SET r.event_id = e.event_id WHERE r.event_id IS NULL;
UPDATE student_registrations
   SET ticket_code = LOWER(HEX(RANDOM_BYTES(16))) WHERE ticket_code IS NULL;
