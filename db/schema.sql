-- ============================================================================
-- Group 3 — Banking Management System (PostgreSQL Database Schema)
-- ============================================================================
-- Run this script after creating the database:
--   CREATE DATABASE banking_db;
--   \c banking_db
-- ============================================================================

CREATE TABLE IF NOT EXISTS customers (
    customer_id   VARCHAR(32) PRIMARY KEY,
    full_name     VARCHAR(120) NOT NULL,
    phone_number  VARCHAR(40)  NOT NULL,
    email         VARCHAR(120) DEFAULT '',
    address       VARCHAR(255) DEFAULT '',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number   VARCHAR(32) PRIMARY KEY,
    customer_id      VARCHAR(32) NOT NULL REFERENCES customers(customer_id) ON DELETE CASCADE,
    account_type     VARCHAR(20) NOT NULL CHECK (account_type IN ('Savings', 'Current')),
    balance          NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    minimum_balance  NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    interest_rate    NUMERIC(6, 4)  NOT NULL DEFAULT 0.0000,
    overdraft_limit  NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id         VARCHAR(32) PRIMARY KEY,
    account_number         VARCHAR(32) NOT NULL REFERENCES accounts(account_number) ON DELETE CASCADE,
    transaction_type       VARCHAR(24) NOT NULL,
    amount                 NUMERIC(15, 2) NOT NULL CHECK (amount > 0),
    balance_after          NUMERIC(15, 2) NOT NULL,
    tx_timestamp           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description            VARCHAR(255) DEFAULT '',
    related_account_number VARCHAR(32) DEFAULT '-'
);

CREATE INDEX IF NOT EXISTS idx_accounts_customer_id ON accounts(customer_id);
CREATE INDEX IF NOT EXISTS idx_transactions_account_number ON transactions(account_number);
CREATE INDEX IF NOT EXISTS idx_transactions_timestamp ON transactions(tx_timestamp DESC);
