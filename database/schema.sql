-- ============================================================
-- Employee Management System - PostgreSQL Database Schema
-- ============================================================
-- Run this script after creating the 'employee_management' database:
--   CREATE DATABASE employee_management;
-- Then connect to 'employee_management' and execute this file.

-- 1. Departments Table
CREATE TABLE IF NOT EXISTS departments (
    department_id   SERIAL PRIMARY KEY,
    department_name VARCHAR(100) UNIQUE NOT NULL,
    location        VARCHAR(100)
);

-- 2. Employees Table
CREATE TABLE IF NOT EXISTS employees (
    employee_id   SERIAL PRIMARY KEY,
    first_name    VARCHAR(50) NOT NULL,
    last_name     VARCHAR(50) NOT NULL,
    email         VARCHAR(100) UNIQUE NOT NULL,
    salary        NUMERIC(10, 2) NOT NULL CHECK (salary >= 0),
    hire_date     DATE DEFAULT CURRENT_DATE,
    department_id INTEGER REFERENCES departments(department_id)
);

-- 3. Indexes for common query patterns
-- Speeds up filtering employees by department and department-wise reports
CREATE INDEX IF NOT EXISTS idx_employees_department_id
    ON employees(department_id);

-- Speeds up searching employees by name
CREATE INDEX IF NOT EXISTS idx_employees_name
    ON employees(last_name, first_name);

-- Speeds up salary range queries and min/max salary reports
CREATE INDEX IF NOT EXISTS idx_employees_salary
    ON employees(salary);

-- 4. Sample Data
INSERT INTO departments (department_name, location) VALUES
    ('Engineering', 'Bengaluru'),
    ('Human Resources', 'Mumbai'),
    ('Finance', 'Pune'),
    ('Marketing', 'Hyderabad')
ON CONFLICT (department_name) DO NOTHING;

INSERT INTO employees (first_name, last_name, email, salary, hire_date, department_id) VALUES
    ('Aarav', 'Sharma', 'aarav.sharma@company.com', 85000.00, '2023-03-15',
        (SELECT department_id FROM departments WHERE department_name = 'Engineering')),
    ('Priya', 'Nair', 'priya.nair@company.com', 92000.00, '2022-07-01',
        (SELECT department_id FROM departments WHERE department_name = 'Engineering')),
    ('Rohan', 'Verma', 'rohan.verma@company.com', 60000.00, '2024-01-10',
        (SELECT department_id FROM departments WHERE department_name = 'Human Resources')),
    ('Sneha', 'Kulkarni', 'sneha.kulkarni@company.com', 74000.00, '2023-09-20',
        (SELECT department_id FROM departments WHERE department_name = 'Finance')),
    ('Vikram', 'Patel', 'vikram.patel@company.com', 68000.00, '2024-05-05',
        (SELECT department_id FROM departments WHERE department_name = 'Marketing'))
ON CONFLICT (email) DO NOTHING;
