-- alter_department.sql
-- Adds constraints (unique keys, checks, foreign keys) after the tables exist.

USE academic_erp;

ALTER TABLE departments
    ADD CONSTRAINT uk_departments_name UNIQUE (name),
    ADD CONSTRAINT chk_departments_capacity CHECK (capacity > 0);

ALTER TABLE employees
    ADD CONSTRAINT uk_employees_email UNIQUE (email),
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT;
