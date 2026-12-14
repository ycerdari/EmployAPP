-- EmployAPP Employee 201 schema: fresh installation.
-- Existing installations should use the migration script instead.
CREATE DATABASE IF NOT EXISTS hrdb CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hrdb;

CREATE TABLE IF NOT EXISTS employee (
    seq INT NOT NULL AUTO_INCREMENT UNIQUE,
    emp_id VARCHAR(30) PRIMARY KEY,
    last_name VARCHAR(50) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    middle_initial CHAR(1),
    gender VARCHAR(10),
    birth_date DATE,
    civil_status VARCHAR(20),
    address VARCHAR(150),
    contact_no VARCHAR(20),
    email VARCHAR(80),
    emergency_contact_name VARCHAR(100),
    emergency_contact_relationship VARCHAR(50),
    emergency_contact_no VARCHAR(20),
    department VARCHAR(50),
    position VARCHAR(50),
    employment_type VARCHAR(30),
    date_hired DATE,
    salary DECIMAL(10,2),
    status VARCHAR(20) NOT NULL DEFAULT 'Active',
    sss_no VARCHAR(20),
    tin_no VARCHAR(20),
    philhealth_no VARCHAR(20),
    pagibig_no VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deactivated_at TIMESTAMP NULL DEFAULT NULL,
    INDEX idx_department (department),
    INDEX idx_status (status),
    CONSTRAINT chk_employee_status CHECK (status IN ('Active', 'On leave', 'Inactive')),
    CONSTRAINT chk_employee_salary CHECK (salary >= 0)
) ENGINE=InnoDB;

-- No personal employee records are distributed with this script.
-- Configure a local database user separately and copy db.properties.example.
