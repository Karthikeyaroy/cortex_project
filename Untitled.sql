CREATE DATABASE cortex_ledger;

USE cortex_ledger;

-- Table for User Details
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table for Bank Accounts
CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    account_type VARCHAR(20) NOT NULL, -- e.g., SAVINGS, CURRENT
    balance DECIMAL(15, 2) DEFAULT 0.00,
    account_holder_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Table for Money Movements
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(15, 2) NOT NULL,
    description VARCHAR(255),
    transaction_type VARCHAR(20) NOT NULL, -- e.g., TRANSFER, DEPOSIT
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    source_account_id BIGINT,
    target_account_id BIGINT,
    FOREIGN KEY (source_account_id) REFERENCES accounts(id),
    FOREIGN KEY (target_account_id) REFERENCES accounts(id)
);


-- Here the ATM tables 

-- 1. Table to track physical ATM machines
CREATE TABLE atm_machines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    atm_code VARCHAR(20) UNIQUE NOT NULL, -- e.g., ATM-MUM-001
    location VARCHAR(255),
    branch_name VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    current_cash_balance DECIMAL(15, 2) DEFAULT 0.00 -- To track if ATM runs out of cash
);

-- 2. Table for ATM Cards (linked to Accounts)
CREATE TABLE atm_cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT NOT NULL,
    card_number VARCHAR(16) UNIQUE NOT NULL,
    pin_hash VARCHAR(255) NOT NULL, -- Never store raw PIN
    expiry_date DATE NOT NULL,
    is_blocked BOOLEAN DEFAULT FALSE,
    cvv VARCHAR(3),
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);


-- 3. Table for ATM-specific transactions
-- This helps distinguish between a Mobile Transfer and a physical ATM withdrawal
CREATE TABLE atm_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    atm_id BIGINT NOT NULL,
    card_id BIGINT NOT NULL,
    session_start TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    session_end TIMESTAMP,
    status VARCHAR(20), -- e.g., SUCCESS, FAILED, TIMEOUT
    FOREIGN KEY (atm_id) REFERENCES atm_machines(id),
    FOREIGN KEY (card_id) REFERENCES atm_cards(id)
);
