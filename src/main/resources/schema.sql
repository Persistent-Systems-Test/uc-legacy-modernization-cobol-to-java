-- =============================================================================
-- CardDemo Batch Processing Schema
-- Migrated from VSAM KSDS/ESDS files to relational tables
-- =============================================================================

-- Customer table (from CUSTDATA VSAM KSDS, key: CUST-ID PIC 9(09))
CREATE TABLE IF NOT EXISTS customer (
    customer_id BIGINT PRIMARY KEY,
    first_name VARCHAR(25),
    middle_name VARCHAR(25),
    last_name VARCHAR(25),
    address_line1 VARCHAR(50),
    address_line2 VARCHAR(50),
    city VARCHAR(25),
    state VARCHAR(2),
    zip_code VARCHAR(10),
    phone VARCHAR(15),
    ssn VARCHAR(11),
    credit_score VARCHAR(3)
);

-- Account table (from ACCTDATA VSAM KSDS, key: ACCT-ID PIC 9(11))
CREATE TABLE IF NOT EXISTS account (
    account_id BIGINT PRIMARY KEY,
    account_status VARCHAR(1) DEFAULT 'Y',
    current_balance DECIMAL(12,2) DEFAULT 0.00,
    credit_limit DECIMAL(12,2) DEFAULT 0.00,
    cash_advance_limit DECIMAL(12,2) DEFAULT 0.00,
    open_date DATE,
    expiration_date DATE,
    reissue_date VARCHAR(10),
    current_cycle_credit DECIMAL(12,2) DEFAULT 0.00,
    current_cycle_debit DECIMAL(12,2) DEFAULT 0.00,
    group_id VARCHAR(10)
);

-- Card cross-reference (from CARDXREF VSAM KSDS, key: XREF-CARD-NUM PIC X(16))
CREATE TABLE IF NOT EXISTS card_xref (
    card_number VARCHAR(16) PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL
);

-- Card table (from CARDDATA VSAM KSDS, key: CARD-NUM PIC X(16))
CREATE TABLE IF NOT EXISTS card (
    card_number VARCHAR(16) PRIMARY KEY,
    customer_id BIGINT,
    account_id BIGINT,
    card_status VARCHAR(1) DEFAULT 'Y',
    expiration_date DATE
);

-- Transaction master (from TRANSACT VSAM KSDS, key: TRANS-ID PIC X(16))
CREATE TABLE IF NOT EXISTS transaction_master (
    transaction_id VARCHAR(16) PRIMARY KEY,
    account_id BIGINT,
    transaction_type_code VARCHAR(2),
    transaction_category_code INTEGER,
    transaction_source VARCHAR(10),
    transaction_description VARCHAR(50),
    transaction_amount DECIMAL(12,2),
    merchant_id VARCHAR(15),
    merchant_name VARCHAR(50),
    merchant_city VARCHAR(25),
    merchant_zip VARCHAR(10),
    card_number VARCHAR(16),
    origin_timestamp TIMESTAMP,
    processed_timestamp TIMESTAMP
);

-- Transaction category balance (from TCATBALF VSAM KSDS,
-- composite key: ACCT-ID + TYPE-CD + CAT-CD)
CREATE TABLE IF NOT EXISTS transaction_category_balance (
    account_id BIGINT NOT NULL,
    transaction_type_code VARCHAR(2) NOT NULL,
    transaction_category_code INTEGER NOT NULL,
    balance DECIMAL(12,2) DEFAULT 0.00,
    PRIMARY KEY (account_id, transaction_type_code, transaction_category_code)
);

-- Disclosure group (from DISCGRP VSAM KSDS,
-- composite key: ACCT-GROUP-ID + TRAN-TYPE-CD + TRAN-CAT-CD)
CREATE TABLE IF NOT EXISTS disclosure_group (
    account_group_id VARCHAR(10) NOT NULL,
    transaction_type_code VARCHAR(2) NOT NULL,
    transaction_category_code INTEGER NOT NULL,
    interest_rate DECIMAL(6,4),
    minimum_charge DECIMAL(8,2),
    PRIMARY KEY (account_group_id, transaction_type_code, transaction_category_code)
);

-- Transaction type reference (from TRANTYPE VSAM KSDS, key: TRAN-TYPE PIC X(02))
CREATE TABLE IF NOT EXISTS transaction_type (
    type_code VARCHAR(2) PRIMARY KEY,
    type_description VARCHAR(50)
);

-- Transaction category reference (from TRANCATG VSAM KSDS,
-- composite key: TYPE-CD + CAT-CD)
CREATE TABLE IF NOT EXISTS transaction_category (
    type_code VARCHAR(2) NOT NULL,
    category_code INTEGER NOT NULL,
    category_description VARCHAR(50),
    PRIMARY KEY (type_code, category_code)
);

-- Pending authorization (from IMS DLI segments in CBPAUP0C)
CREATE TABLE IF NOT EXISTS pending_authorization (
    authorization_id VARCHAR(16) PRIMARY KEY,
    card_number VARCHAR(16),
    account_id BIGINT,
    amount DECIMAL(12,2),
    authorization_timestamp TIMESTAMP,
    expiration_timestamp TIMESTAMP,
    merchant_id VARCHAR(15),
    status VARCHAR(10) DEFAULT 'PENDING'
);

-- System-generated transactions (staging table for COMBTRAN merge)
CREATE TABLE IF NOT EXISTS system_generated_transactions (
    transaction_id VARCHAR(16) PRIMARY KEY,
    account_id BIGINT,
    transaction_type_code VARCHAR(2),
    transaction_category_code INTEGER,
    transaction_source VARCHAR(10),
    transaction_description VARCHAR(50),
    transaction_amount DECIMAL(12,2),
    card_number VARCHAR(16),
    origin_timestamp TIMESTAMP,
    processed_timestamp TIMESTAMP
);

-- Indexes for batch processing performance
CREATE INDEX IF NOT EXISTS idx_card_xref_account ON card_xref(account_id);
CREATE INDEX IF NOT EXISTS idx_transaction_card ON transaction_master(card_number);
CREATE INDEX IF NOT EXISTS idx_transaction_account ON transaction_master(account_id);
CREATE INDEX IF NOT EXISTS idx_transaction_processed ON transaction_master(processed_timestamp);
CREATE INDEX IF NOT EXISTS idx_pending_auth_expiration ON pending_authorization(expiration_timestamp, status);
