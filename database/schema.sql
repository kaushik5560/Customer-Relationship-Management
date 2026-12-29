-- =========================================================
-- CRM Software Database Schema (MySQL 8.x)
-- Matches JPA Entities in crm-backend
-- =========================================================

CREATE DATABASE IF NOT EXISTS crm_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE crm_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL, -- ADMIN or SALES
    created_at DATETIME(6) NOT NULL
);

-- 2. Customers Table
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(160) NOT NULL,
    phone VARCHAR(40),
    company VARCHAR(150),
    address VARCHAR(300),
    assigned_sales_rep_id BIGINT,
    notes TEXT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_customers_sales_rep
        FOREIGN KEY (assigned_sales_rep_id) REFERENCES users(id)
        ON DELETE SET NULL
);

-- 3. Leads Table
CREATE TABLE IF NOT EXISTS leads (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    contact_info VARCHAR(200) NOT NULL,
    source VARCHAR(30) NOT NULL, -- REFERRAL, ADS, WEB
    status VARCHAR(30) NOT NULL, -- NEW, CONTACTED, CONVERTED, LOST
    assigned_sales_rep_id BIGINT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_leads_sales_rep
        FOREIGN KEY (assigned_sales_rep_id) REFERENCES users(id)
        ON DELETE SET NULL
);

-- 4. Tasks Table
CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    due_date DATE,
    priority VARCHAR(20) NOT NULL, -- LOW, MEDIUM, HIGH
    assigned_to_id BIGINT,
    status VARCHAR(30) NOT NULL, -- OPEN, IN_PROGRESS, COMPLETED
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_tasks_assigned_to
        FOREIGN KEY (assigned_to_id) REFERENCES users(id)
        ON DELETE SET NULL
);

-- 5. Sales Table
CREATE TABLE IF NOT EXISTS sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    amount DECIMAL(14, 2) NOT NULL,
    status VARCHAR(30) NOT NULL, -- PROPOSAL, NEGOTIATION, CLOSED_WON, CLOSED_LOST
    sale_date DATE NOT NULL,
    assigned_sales_rep_id BIGINT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_sales_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_sales_sales_rep
        FOREIGN KEY (assigned_sales_rep_id) REFERENCES users(id)
        ON DELETE SET NULL
);

-- Helpful Indexes
CREATE INDEX idx_customers_sales_rep ON customers(assigned_sales_rep_id);
CREATE INDEX idx_leads_status ON leads(status);
CREATE INDEX idx_leads_sales_rep ON leads(assigned_sales_rep_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_assigned_to ON tasks(assigned_to_id);
CREATE INDEX idx_sales_status ON sales(status);
CREATE INDEX idx_sales_customer ON sales(customer_id);
CREATE INDEX idx_sales_rep ON sales(assigned_sales_rep_id);
