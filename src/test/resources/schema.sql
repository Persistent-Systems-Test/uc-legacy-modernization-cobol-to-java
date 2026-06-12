-- CardDemo PostgreSQL Schema
-- Migrated from VSAM KSDS file definitions (see app/csd/CARDDEMO.CSD)

-- Accounts table (from ACCTDAT VSAM file, copybook CVACT01Y)
CREATE TABLE IF NOT EXISTS accounts (
    acct_id             BIGINT PRIMARY KEY,
    active_status       CHAR(1) NOT NULL DEFAULT 'Y',
    current_balance     DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    credit_limit        DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    cash_credit_limit   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    open_date           DATE,
    expiration_date     DATE,
    reissue_date        DATE,
    curr_cyc_credit     DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    curr_cyc_debit      DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    addr_zip            VARCHAR(10),
    group_id            VARCHAR(10),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Cards table (from CARDDAT VSAM file, copybook CVACT02Y)
CREATE TABLE IF NOT EXISTS cards (
    card_number         VARCHAR(16) PRIMARY KEY,
    acct_id             BIGINT NOT NULL REFERENCES accounts(acct_id),
    cvv_code            VARCHAR(3),
    embossed_name       VARCHAR(50),
    expiration_date     DATE,
    active_status       CHAR(1) NOT NULL DEFAULT 'Y',
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Card cross-reference table (from CCXREF VSAM file, copybook CVACT03Y)
CREATE TABLE IF NOT EXISTS card_xrefs (
    card_number         VARCHAR(16) PRIMARY KEY,
    cust_id             BIGINT NOT NULL,
    acct_id             BIGINT NOT NULL REFERENCES accounts(acct_id),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Customers table (from CUSTDAT VSAM file, copybook CVCUS01Y)
CREATE TABLE IF NOT EXISTS customers (
    cust_id             BIGINT PRIMARY KEY,
    first_name          VARCHAR(25),
    middle_name         VARCHAR(25),
    last_name           VARCHAR(25),
    addr_line_1         VARCHAR(50),
    addr_line_2         VARCHAR(50),
    addr_line_3         VARCHAR(50),
    addr_state_cd       CHAR(2),
    addr_country_cd     CHAR(3),
    addr_zip            VARCHAR(10),
    phone_num_1         VARCHAR(15),
    phone_num_2         VARCHAR(15),
    ssn                 VARCHAR(9),
    govt_issued_id      VARCHAR(20),
    dob                 DATE,
    eft_account_id      VARCHAR(10),
    pri_card_holder_ind CHAR(1),
    fico_credit_score   INTEGER,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Transactions table (from TRANSACT VSAM file, copybook CVTRA05Y)
CREATE TABLE IF NOT EXISTS transactions (
    tran_id             VARCHAR(16) PRIMARY KEY,
    tran_type_cd        CHAR(2) NOT NULL,
    tran_cat_cd         INTEGER NOT NULL,
    tran_source         VARCHAR(10),
    tran_desc           VARCHAR(100),
    tran_amt            DECIMAL(11,2) NOT NULL,
    merchant_id         BIGINT,
    merchant_name       VARCHAR(50),
    merchant_city       VARCHAR(50),
    merchant_zip        VARCHAR(10),
    card_number         VARCHAR(16),
    orig_ts             TIMESTAMP,
    proc_ts             TIMESTAMP,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Transaction types (from TRANTYPE file, copybook CVTRA03Y)
CREATE TABLE IF NOT EXISTS transaction_types (
    tran_type           CHAR(2) PRIMARY KEY,
    tran_type_desc      VARCHAR(50)
);

-- Transaction categories (from TRANCATG file, copybook CVTRA04Y)
CREATE TABLE IF NOT EXISTS transaction_categories (
    tran_type_cd        CHAR(2) NOT NULL,
    tran_cat_cd         INTEGER NOT NULL,
    tran_cat_type_desc  VARCHAR(50),
    PRIMARY KEY (tran_type_cd, tran_cat_cd)
);

-- Disclosure groups (from DISCGRP file, copybook CVTRA02Y)
CREATE TABLE IF NOT EXISTS disclosure_groups (
    acct_group_id       VARCHAR(10) NOT NULL,
    tran_type_cd        CHAR(2) NOT NULL,
    tran_cat_cd         INTEGER NOT NULL,
    interest_rate       DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (acct_group_id, tran_type_cd, tran_cat_cd)
);

-- Transaction category balances (from TCATBAL file, copybook CVTRA01Y)
CREATE TABLE IF NOT EXISTS transaction_category_balances (
    acct_id             BIGINT NOT NULL REFERENCES accounts(acct_id),
    tran_type_cd        CHAR(2) NOT NULL,
    tran_cat_cd         INTEGER NOT NULL,
    balance             DECIMAL(11,2) NOT NULL DEFAULT 0.00,
    PRIMARY KEY (acct_id, tran_type_cd, tran_cat_cd)
);

-- Users/Security table (from USRSEC file, copybook CSUSR01Y)
CREATE TABLE IF NOT EXISTS users (
    usr_id              VARCHAR(8) PRIMARY KEY,
    usr_fname           VARCHAR(20),
    usr_lname           VARCHAR(20),
    usr_pwd             VARCHAR(255),
    usr_type            CHAR(1) NOT NULL DEFAULT 'U',
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes matching VSAM alternate index paths (CARDAIX, CXACAIX)
CREATE INDEX IF NOT EXISTS idx_cards_acct_id ON cards(acct_id);
CREATE INDEX IF NOT EXISTS idx_card_xrefs_acct_id ON card_xrefs(acct_id);
CREATE INDEX IF NOT EXISTS idx_card_xrefs_cust_id ON card_xrefs(cust_id);
CREATE INDEX IF NOT EXISTS idx_transactions_card_number ON transactions(card_number);
CREATE INDEX IF NOT EXISTS idx_transactions_tran_type ON transactions(tran_type_cd, tran_cat_cd);
CREATE INDEX IF NOT EXISTS idx_customers_last_name ON customers(last_name);
