-- Back up hrdb before running. Intended for the original EmployAPP schema.
USE hrdb;
ALTER TABLE employee
    ADD COLUMN IF NOT EXISTS civil_status VARCHAR(20),
    ADD COLUMN IF NOT EXISTS emergency_contact_name VARCHAR(100),
    ADD COLUMN IF NOT EXISTS emergency_contact_relationship VARCHAR(50),
    ADD COLUMN IF NOT EXISTS emergency_contact_no VARCHAR(20),
    ADD COLUMN IF NOT EXISTS employment_type VARCHAR(30),
    ADD COLUMN IF NOT EXISTS sss_no VARCHAR(20),
    ADD COLUMN IF NOT EXISTS tin_no VARCHAR(20),
    ADD COLUMN IF NOT EXISTS philhealth_no VARCHAR(20),
    ADD COLUMN IF NOT EXISTS pagibig_no VARCHAR(20),
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS deactivated_at TIMESTAMP NULL DEFAULT NULL;
-- Review existing status and salary values before adding stricter constraints.
-- Historical creation dates are unknown; added timestamps reflect migration time.
