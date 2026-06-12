-- Flyway Migration V1: Core CardDemo Tables
-- Migrated from COBOL VSAM copybooks to normalized PostgreSQL schema.
-- Source copybooks: CVACT01Y, CVACT02Y, CVACT03Y, CVCUS01Y, CSUSR01Y

-- =============================================================================
-- customers (from CVCUS01Y.cpy — Customer Record, VSAM KSDS key: CUST-ID)
-- =============================================================================
CREATE TABLE customers (
    customer_id         INTEGER         NOT NULL,
    first_name          VARCHAR(25)     NOT NULL,
    middle_name         VARCHAR(25),
    last_name           VARCHAR(25)     NOT NULL,
    address_line_1      VARCHAR(50),
    address_line_2      VARCHAR(50),
    address_line_3      VARCHAR(50),
    address_state_code  CHAR(2),
    address_country_code CHAR(3),
    address_zip         VARCHAR(10),
    phone_number_1      VARCHAR(15),
    phone_number_2      VARCHAR(15),
    ssn                 INTEGER,
    government_issued_id VARCHAR(20),
    date_of_birth       DATE,
    eft_account_id      VARCHAR(10),
    primary_cardholder_ind CHAR(1),
    fico_credit_score   SMALLINT,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_customers PRIMARY KEY (customer_id),
    CONSTRAINT chk_customers_fico CHECK (fico_credit_score BETWEEN 0 AND 999)
);

CREATE INDEX idx_customers_last_name ON customers (last_name);
CREATE INDEX idx_customers_ssn ON customers (ssn);

-- =============================================================================
-- accounts (from CVACT01Y.cpy — Account Record, VSAM KSDS key: ACCT-ID)
-- =============================================================================
CREATE TABLE accounts (
    account_id          BIGINT          NOT NULL,
    active_status       CHAR(1)         NOT NULL DEFAULT 'Y',
    current_balance     DECIMAL(15,2)   NOT NULL DEFAULT 0.00,
    credit_limit        DECIMAL(15,2)   NOT NULL DEFAULT 0.00,
    cash_credit_limit   DECIMAL(15,2)   NOT NULL DEFAULT 0.00,
    open_date           DATE,
    expiration_date     DATE,
    reissue_date        DATE,
    current_cycle_credit DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    current_cycle_debit DECIMAL(15,2)   NOT NULL DEFAULT 0.00,
    address_zip         VARCHAR(10),
    group_id            VARCHAR(10),
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_accounts PRIMARY KEY (account_id)
);

CREATE INDEX idx_accounts_group_id ON accounts (group_id);
CREATE INDEX idx_accounts_active_status ON accounts (active_status);

-- =============================================================================
-- cards (from CVACT02Y.cpy — Card Record, VSAM KSDS key: CARD-NUM)
-- =============================================================================
CREATE TABLE cards (
    card_number         CHAR(16)        NOT NULL,
    account_id          BIGINT          NOT NULL,
    cvv_code            SMALLINT        NOT NULL,
    embossed_name       VARCHAR(50),
    expiration_date     DATE,
    active_status       CHAR(1)         NOT NULL DEFAULT 'Y',
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_cards PRIMARY KEY (card_number),
    CONSTRAINT fk_cards_account FOREIGN KEY (account_id) REFERENCES accounts (account_id)
);

CREATE INDEX idx_cards_account_id ON cards (account_id);

-- =============================================================================
-- card_account_xref (from CVACT03Y.cpy — Card Cross-Reference, VSAM KSDS key: XREF-CARD-NUM)
-- =============================================================================
CREATE TABLE card_account_xref (
    card_number         CHAR(16)        NOT NULL,
    customer_id         INTEGER         NOT NULL,
    account_id          BIGINT          NOT NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_card_account_xref PRIMARY KEY (card_number),
    CONSTRAINT fk_xref_card FOREIGN KEY (card_number) REFERENCES cards (card_number),
    CONSTRAINT fk_xref_customer FOREIGN KEY (customer_id) REFERENCES customers (customer_id),
    CONSTRAINT fk_xref_account FOREIGN KEY (account_id) REFERENCES accounts (account_id)
);

CREATE INDEX idx_xref_customer_id ON card_account_xref (customer_id);
CREATE INDEX idx_xref_account_id ON card_account_xref (account_id);

-- =============================================================================
-- user_security (from CSUSR01Y.cpy — User Security Record, VSAM KSDS key: SEC-USR-ID)
-- =============================================================================
CREATE TABLE user_security (
    user_id             VARCHAR(8)      NOT NULL,
    first_name          VARCHAR(20),
    last_name           VARCHAR(20),
    password_hash       VARCHAR(255)    NOT NULL,
    user_type           CHAR(1)         NOT NULL DEFAULT 'U',
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_security PRIMARY KEY (user_id),
    CONSTRAINT chk_user_type CHECK (user_type IN ('A', 'U'))
);
