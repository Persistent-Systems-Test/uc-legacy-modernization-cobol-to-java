-- Flyway Migration V3: Authorization & Fraud Tables
-- Migrated from IMS DBD (DBPAUTP0) and DB2 DDL (AUTHFRDS).

-- =============================================================================
-- pending_auth_summary (from IMS DBPAUTP0.dbd — PAUTSUM0 root segment)
-- Represents the pending authorization summary per account (IMS HIDAM root).
-- =============================================================================
CREATE TABLE pending_auth_summary (
    account_id          BIGINT          NOT NULL,
    pending_auth_count  INTEGER         NOT NULL DEFAULT 0,
    total_pending_amount DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    oldest_pending_amount DECIMAL(15,2),
    oldest_pending_date DATE,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_pending_auth_summary PRIMARY KEY (account_id),
    CONSTRAINT fk_pas_account FOREIGN KEY (account_id) REFERENCES accounts (account_id)
);

-- =============================================================================
-- pending_auth_details (from IMS DBPAUTP0.dbd — PAUTDTL1 child segment)
-- Represents individual pending authorization details (IMS child of PAUTSUM0).
-- =============================================================================
CREATE TABLE pending_auth_details (
    id                  BIGSERIAL       NOT NULL,
    account_id          BIGINT          NOT NULL,
    auth_timestamp_key  VARCHAR(8)      NOT NULL,
    card_number         CHAR(16)        NOT NULL,
    auth_amount         DECIMAL(15,2)   NOT NULL,
    merchant_id         VARCHAR(15),
    merchant_name       VARCHAR(50),
    auth_type_code      CHAR(4),
    auth_timestamp      TIMESTAMP       NOT NULL,
    auth_status         CHAR(1)         NOT NULL DEFAULT 'P',
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_pending_auth_details PRIMARY KEY (id),
    CONSTRAINT fk_pad_summary FOREIGN KEY (account_id)
        REFERENCES pending_auth_summary (account_id) ON DELETE CASCADE,
    CONSTRAINT fk_pad_card FOREIGN KEY (card_number) REFERENCES cards (card_number)
);

CREATE INDEX idx_pad_account_id ON pending_auth_details (account_id);
CREATE INDEX idx_pad_card_number ON pending_auth_details (card_number);
CREATE INDEX idx_pad_auth_timestamp ON pending_auth_details (auth_timestamp);
CREATE UNIQUE INDEX idx_pad_account_tskey ON pending_auth_details (account_id, auth_timestamp_key);

-- =============================================================================
-- auth_fraud_records (from DB2 AUTHFRDS table / XAUTHFRD index)
-- =============================================================================
CREATE TABLE auth_fraud_records (
    card_number         CHAR(16)        NOT NULL,
    auth_timestamp      TIMESTAMP       NOT NULL,
    auth_type           CHAR(4),
    card_expiry_date    CHAR(4),
    message_type        CHAR(6),
    message_source      CHAR(6),
    auth_id_code        CHAR(6),
    auth_response_code  CHAR(2),
    auth_response_reason CHAR(4),
    processing_code     CHAR(6),
    transaction_amount  DECIMAL(15,2),
    approved_amount     DECIMAL(15,2),
    merchant_category_code CHAR(4),
    acquirer_country_code CHAR(3),
    pos_entry_mode      SMALLINT,
    merchant_id         VARCHAR(15),
    merchant_name       VARCHAR(22),
    merchant_city       VARCHAR(13),
    merchant_state      CHAR(2),
    merchant_zip        VARCHAR(9),
    transaction_id      CHAR(15),
    match_status        CHAR(1),
    auth_fraud          CHAR(1),
    fraud_report_date   DATE,
    account_id          BIGINT,
    customer_id         INTEGER,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_auth_fraud_records PRIMARY KEY (card_number, auth_timestamp),
    CONSTRAINT fk_afr_account FOREIGN KEY (account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_afr_customer FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
);

CREATE INDEX idx_afr_account_id ON auth_fraud_records (account_id);
CREATE INDEX idx_afr_fraud ON auth_fraud_records (auth_fraud);
CREATE INDEX idx_afr_fraud_date ON auth_fraud_records (fraud_report_date);
