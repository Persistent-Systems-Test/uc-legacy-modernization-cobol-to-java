-- Flyway Migration V2: Transaction-Related Tables
-- Migrated from COBOL VSAM copybooks and DB2 DDL.
-- Source: CVTRA01Y-CVTRA06Y, TRNTYPE.ddl, TRNTYCAT.ddl

-- =============================================================================
-- transaction_types (from CVTRA03Y.cpy / DB2 TRANSACTION_TYPE table)
-- =============================================================================
CREATE TABLE transaction_types (
    type_code           CHAR(2)         NOT NULL,
    description         VARCHAR(50)     NOT NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_transaction_types PRIMARY KEY (type_code)
);

-- =============================================================================
-- transaction_type_categories (from CVTRA04Y.cpy / DB2 TRANSACTION_TYPE_CATEGORY table)
-- =============================================================================
CREATE TABLE transaction_type_categories (
    type_code           CHAR(2)         NOT NULL,
    category_code       SMALLINT        NOT NULL,
    description         VARCHAR(50)     NOT NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_transaction_type_categories PRIMARY KEY (type_code, category_code),
    CONSTRAINT fk_ttc_type FOREIGN KEY (type_code) REFERENCES transaction_types (type_code)
        ON DELETE RESTRICT
);

-- =============================================================================
-- transactions (from CVTRA05Y.cpy — Transaction Record, VSAM KSDS key: TRAN-ID)
-- =============================================================================
CREATE TABLE transactions (
    transaction_id      CHAR(16)        NOT NULL,
    type_code           CHAR(2)         NOT NULL,
    category_code       SMALLINT        NOT NULL,
    source              VARCHAR(10),
    description         VARCHAR(100),
    amount              DECIMAL(15,2)   NOT NULL,
    merchant_id         INTEGER,
    merchant_name       VARCHAR(50),
    merchant_city       VARCHAR(50),
    merchant_zip        VARCHAR(10),
    card_number         CHAR(16)        NOT NULL,
    origin_timestamp    TIMESTAMP,
    processed_timestamp TIMESTAMP,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_transactions PRIMARY KEY (transaction_id),
    CONSTRAINT fk_tran_card FOREIGN KEY (card_number) REFERENCES cards (card_number),
    CONSTRAINT fk_tran_type FOREIGN KEY (type_code) REFERENCES transaction_types (type_code)
);

CREATE INDEX idx_transactions_card_number ON transactions (card_number);
CREATE INDEX idx_transactions_type_code ON transactions (type_code);
CREATE INDEX idx_transactions_origin_ts ON transactions (origin_timestamp);

-- =============================================================================
-- daily_transactions (from CVTRA06Y.cpy — Daily Transaction batch file)
-- Same structure as transactions but partitioned for daily batch processing.
-- =============================================================================
CREATE TABLE daily_transactions (
    transaction_id      CHAR(16)        NOT NULL,
    type_code           CHAR(2)         NOT NULL,
    category_code       SMALLINT        NOT NULL,
    source              VARCHAR(10),
    description         VARCHAR(100),
    amount              DECIMAL(15,2)   NOT NULL,
    merchant_id         INTEGER,
    merchant_name       VARCHAR(50),
    merchant_city       VARCHAR(50),
    merchant_zip        VARCHAR(10),
    card_number         CHAR(16)        NOT NULL,
    origin_timestamp    TIMESTAMP,
    processed_timestamp TIMESTAMP,
    batch_date          DATE            NOT NULL DEFAULT CURRENT_DATE,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_daily_transactions PRIMARY KEY (transaction_id, batch_date),
    CONSTRAINT fk_dtran_card FOREIGN KEY (card_number) REFERENCES cards (card_number),
    CONSTRAINT fk_dtran_type FOREIGN KEY (type_code) REFERENCES transaction_types (type_code)
);

CREATE INDEX idx_daily_tran_batch_date ON daily_transactions (batch_date);
CREATE INDEX idx_daily_tran_card_number ON daily_transactions (card_number);

-- =============================================================================
-- transaction_category_balances (from CVTRA01Y.cpy — VSAM composite key)
-- =============================================================================
CREATE TABLE transaction_category_balances (
    account_id          BIGINT          NOT NULL,
    type_code           CHAR(2)         NOT NULL,
    category_code       SMALLINT        NOT NULL,
    balance             DECIMAL(15,2)   NOT NULL DEFAULT 0.00,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tran_cat_bal PRIMARY KEY (account_id, type_code, category_code),
    CONSTRAINT fk_tcb_account FOREIGN KEY (account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_tcb_type FOREIGN KEY (type_code) REFERENCES transaction_types (type_code)
);

-- =============================================================================
-- disclosure_groups (from CVTRA02Y.cpy — interest rate configuration per group)
-- =============================================================================
CREATE TABLE disclosure_groups (
    account_group_id    VARCHAR(10)     NOT NULL,
    transaction_type_code CHAR(2)       NOT NULL,
    transaction_category_code SMALLINT  NOT NULL,
    interest_rate       DECIMAL(6,2)    NOT NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_disclosure_groups PRIMARY KEY (account_group_id, transaction_type_code, transaction_category_code),
    CONSTRAINT fk_dg_type FOREIGN KEY (transaction_type_code) REFERENCES transaction_types (type_code)
);
