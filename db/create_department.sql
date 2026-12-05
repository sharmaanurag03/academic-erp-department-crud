-- create_department.sql
-- Creates the schema and tables needed for use case 4.1 (Department CRUD).
-- Only the classes relevant to this use case are included: Departments, Employees.

CREATE DATABASE IF NOT EXISTS academic_erp;
USE academic_erp;

DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

CREATE TABLE departments (
    department_id INT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    capacity      INT          NOT NULL,
    PRIMARY KEY (department_id)
);

CREATE TABLE employees (
    employee_id     INT          NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50),
    email           VARCHAR(100) NOT NULL,
    title           VARCHAR(100),
    photograph_path VARCHAR(255),
    department      INT,
    PRIMARY KEY (employee_id)
);
