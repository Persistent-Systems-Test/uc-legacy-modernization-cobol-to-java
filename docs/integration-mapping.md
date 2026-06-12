# CardDemo Integration Layer Migration Mapping

## Overview

This document maps legacy mainframe integration components (IBM MQ queues, IMS DLI
segments, DB2 tables) to their modernized equivalents (Kafka topics, PostgreSQL tables).

---

## 1. MQ Queue → Kafka Topic Mapping

| Legacy MQ Queue | CICS Txn | COBOL Program | Kafka Topic | Key | Schema | Notes |
|---|---|---|---|---|---|---|
| Auth Request Queue (MQOPEN by COPAUA0C) | CP00 | COPAUA0C | `carddemo.auth.request` | `cardNumber` | `authorization-request.avsc` | Request queue consumed via MQGET with wait interval. Triggered by CMQTML trigger data via CICS START. Process limit: 500 msgs/cycle. |
| Auth Reply Queue (MQPUT by COPAUA0C) | CP00 | COPAUA0C | `carddemo.auth.reply` | `cardNumber` | `authorization-reply.avsc` | Reply queue written with MQMD correlation ID matching. Response codes from WS-DECLINE-REASON-TABLE. |
| Account Inquiry Input Queue (CDRA) | CDRA | COACCT01 | `carddemo.account.inquiry` | `accountId` | `account-inquiry.avsc` | Request: WS-FUNC (4 bytes) + WS-KEY (11 bytes). Response: VSAM ACCTDAT record or error. Uses SAVE-CORELID for correlation. |
| Account Inquiry Reply Queue | CDRA | COACCT01 | `carddemo.account.inquiry` | `accountId` | `account-inquiry.avsc` | Same topic, discriminated by `messageType` field (REQUEST/RESPONSE). |
| System Date Input Queue (CDRD) | CDRD | CODATE01 | `carddemo.system.date` | `requestId` | `system-date.avsc` | Request triggers CICS ASKTIME/FORMATTIME. Response: MM/DD/YYYY + HH:MM:SS. |
| System Date Reply Queue | CDRD | CODATE01 | `carddemo.system.date` | `requestId` | `system-date.avsc` | Same topic, discriminated by `messageType` field. |
| Error Queue (all MQ programs) | — | COACCT01, CODATE01 | Dead-letter topic (Kafka DLQ) | — | — | Legacy error queue → Kafka dead-letter topic pattern. |

### MQ Copybook → Kafka Header Mapping

| MQ Copybook | MQ Field | Kafka Equivalent |
|---|---|---|
| CMQODV (Object Descriptor) | MQOD-OBJECTNAME | Topic name (configured, not in message) |
| CMQMDV (Message Descriptor) | MQMD-CORRELID | `correlationId` Kafka header |
| CMQMDV | MQMD-MSGID | Kafka record offset + partition (natural key) |
| CMQMDV | MQMD-REPLYTOQ | Reply topic embedded in event schema |
| CMQTML (Trigger Message) | MQTM-TRIGGERDATA | Spring Kafka `@KafkaListener` auto-trigger |
| CMQPMOV (Put Message Options) | MQPMO-OPTIONS | `acks=all` + idempotent producer |
| CMQGMOV (Get Message Options) | MQGMO-WAITINTERVAL | Consumer poll timeout |
| CMQV (Constants) | MQOO-INPUT-SHARED | Consumer group shared subscription |

---

## 2. IMS DLI Segment → PostgreSQL Table Mapping

### Database: DBPAUTP0 (HIDAM/VSAM) — Pending Authorization

| IMS Segment | Type | Size | Key | PostgreSQL Table | Notes |
|---|---|---|---|---|---|
| **PAUTSUM0** (Root) | HIDAM root | 100 bytes | `ACCNTID` (6 bytes, packed decimal) | `pending_auth_summary` | Account-level authorization summary. One row per account. |
| **PAUTDTL1** (Child) | Dependent | 200 bytes | `PAUT9CTS` (8 bytes, char) | `pending_auth_detail` | Individual authorization detail. FK to `pending_auth_summary`. |

### PAUTSUM0 → `pending_auth_summary` Column Mapping

| COBOL Field (CIPAUSMY.cpy) | PIC | PostgreSQL Column | Type | Notes |
|---|---|---|---|---|
| PA-ACCT-ID | S9(11) COMP-3 | `account_id` | BIGINT PK | IMS segment key (ACCNTID) |
| PA-CUST-ID | 9(09) | `customer_id` | BIGINT | |
| PA-AUTH-STATUS | X(01) | `auth_status` | CHAR(1) | |
| PA-ACCOUNT-STATUS | X(02) OCCURS 5 | `account_status_1..5` | CHAR(2)[] | Array of 5 status codes |
| PA-CREDIT-LIMIT | S9(09)V99 COMP-3 | `credit_limit` | DECIMAL(11,2) | |
| PA-CASH-LIMIT | S9(09)V99 COMP-3 | `cash_limit` | DECIMAL(11,2) | |
| PA-CREDIT-BALANCE | S9(09)V99 COMP-3 | `credit_balance` | DECIMAL(11,2) | |
| PA-CASH-BALANCE | S9(09)V99 COMP-3 | `cash_balance` | DECIMAL(11,2) | |
| PA-APPROVED-AUTH-CNT | S9(04) COMP | `approved_auth_count` | INTEGER | |
| PA-DECLINED-AUTH-CNT | S9(04) COMP | `declined_auth_count` | INTEGER | |
| PA-APPROVED-AUTH-AMT | S9(09)V99 COMP-3 | `approved_auth_amount` | DECIMAL(11,2) | |
| PA-DECLINED-AUTH-AMT | S9(09)V99 COMP-3 | `declined_auth_amount` | DECIMAL(11,2) | |

### PAUTDTL1 → `pending_auth_detail` Column Mapping

| COBOL Field (CIPAUDTY.cpy) | PIC | PostgreSQL Column | Type | Notes |
|---|---|---|---|---|
| PA-AUTH-DATE-9C | S9(05) COMP-3 | `auth_date` | DATE | Converted from YYDDD Julian |
| PA-AUTH-TIME-9C | S9(09) COMP-3 | `auth_time` | TIME | 999999999 - value = HHMMSSMMM |
| PA-AUTH-ORIG-DATE | X(06) | `auth_orig_date` | CHAR(6) | YYMMDD format |
| PA-AUTH-ORIG-TIME | X(06) | `auth_orig_time` | CHAR(6) | HHMMSS format |
| PA-CARD-NUM | X(16) | `card_number` | CHAR(16) | |
| PA-AUTH-TYPE | X(04) | `auth_type` | CHAR(4) | |
| PA-CARD-EXPIRY-DATE | X(04) | `card_expiry_date` | CHAR(4) | YYMM |
| PA-MESSAGE-TYPE | X(06) | `message_type` | CHAR(6) | |
| PA-MESSAGE-SOURCE | X(06) | `message_source` | CHAR(6) | |
| PA-AUTH-ID-CODE | X(06) | `auth_id_code` | CHAR(6) | |
| PA-AUTH-RESP-CODE | X(02) | `auth_resp_code` | CHAR(2) | 00=approved |
| PA-AUTH-RESP-REASON | X(04) | `auth_resp_reason` | CHAR(4) | |
| PA-PROCESSING-CODE | 9(06) | `processing_code` | INTEGER | |
| PA-TRANSACTION-AMT | S9(10)V99 COMP-3 | `transaction_amount` | DECIMAL(12,2) | |
| PA-APPROVED-AMT | S9(10)V99 COMP-3 | `approved_amount` | DECIMAL(12,2) | |
| PA-MERCHANT-CATAGORY-CODE | X(04) | `merchant_category_code` | CHAR(4) | |
| PA-ACQR-COUNTRY-CODE | X(03) | `acquirer_country_code` | CHAR(3) | |
| PA-POS-ENTRY-MODE | 9(02) | `pos_entry_mode` | SMALLINT | |
| PA-MERCHANT-ID | X(15) | `merchant_id` | CHAR(15) | |
| PA-MERCHANT-NAME | X(22) | `merchant_name` | VARCHAR(22) | |
| PA-MERCHANT-CITY | X(13) | `merchant_city` | CHAR(13) | |
| PA-MERCHANT-STATE | X(02) | `merchant_state` | CHAR(2) | |
| PA-MERCHANT-ZIP | X(09) | `merchant_zip` | CHAR(9) | |
| PA-TRANSACTION-ID | X(15) | `transaction_id` | CHAR(15) | |
| PA-MATCH-STATUS | X(01) | `match_status` | CHAR(1) | P/D/E/M |
| PA-AUTH-FRAUD | X(01) | `auth_fraud` | CHAR(1) | F=confirmed, R=removed |
| PA-FRAUD-RPT-DATE | X(08) | `fraud_report_date` | DATE | |

### IMS Secondary Index: DBPAUTX0

| IMS Component | PostgreSQL Equivalent |
|---|---|
| DBPAUTX0 (INDEX/VSAM) | PostgreSQL index on `pending_auth_summary.account_id` (inherent as PK) |
| PAUTINDX segment (6 bytes, packed) | B-tree index — no separate table needed |

### IMS DLI Operation → SQL Mapping

| DLI Call | COBOL Program | SQL Equivalent |
|---|---|---|
| `GU PAUTSUM0` (Get Unique) | COPAUA0C, COPAUS0C, COPAUS1C | `SELECT * FROM pending_auth_summary WHERE account_id = ?` |
| `GNP PAUTDTL1` (Get Next within Parent) | COPAUS0C, COPAUS1C | `SELECT * FROM pending_auth_detail WHERE account_id = ? ORDER BY auth_date, auth_time` |
| `ISRT PAUTDTL1` (Insert) | COPAUA0C, PAUDBLOD | `INSERT INTO pending_auth_detail (...)` |
| `ISRT PAUTSUM0` (Insert) | PAUDBLOD | `INSERT INTO pending_auth_summary (...)` |
| `REPL PAUTSUM0` (Replace) | COPAUA0C, COPAUS1C | `UPDATE pending_auth_summary SET ... WHERE account_id = ?` |
| `REPL PAUTDTL1` (Replace) | COPAUS1C | `UPDATE pending_auth_detail SET ... WHERE account_id = ? AND auth_date = ? AND auth_time = ?` |
| `DLET PAUTDTL1` (Delete) | CBPAUP0C | `DELETE FROM pending_auth_detail WHERE account_id = ? AND auth_date = ? AND auth_time = ?` |
| `DLET PAUTSUM0` (Delete) | CBPAUP0C | `DELETE FROM pending_auth_summary WHERE account_id = ? AND NOT EXISTS (SELECT 1 FROM pending_auth_detail WHERE ...)` |
| `GN PAUTSUM0` (Get Next, sequential) | CBPAUP0C, PAUDBUNL | `SELECT * FROM pending_auth_summary ORDER BY account_id` (cursor) |
| `CHKP` (Checkpoint) | CBPAUP0C | `COMMIT` (Spring `@Transactional` boundary) |

### PSB → Repository Access Pattern Mapping

| PSB | PROCOPT | Programs | Repository Pattern |
|---|---|---|---|
| PSBPAUTB | AP (All Processing) | COPAUA0C, COPAUS1C, CBPAUP0C | Full CRUD: `PendingAuthSummaryRepository`, `PendingAuthDetailRepository` |
| PSBPAUTL | L (Load) | PAUDBLOD | Bulk insert: `JdbcTemplate.batchUpdate()` or Spring Batch `JdbcBatchItemWriter` |

---

## 3. DB2 Table → PostgreSQL Table Mapping

### CARDDEMO.AUTHFRDS → `auth_fraud_records`

| DB2 Column | DB2 Type | PostgreSQL Column | PostgreSQL Type | Notes |
|---|---|---|---|---|
| CARD_NUM | CHAR(16) NOT NULL | `card_number` | CHAR(16) NOT NULL | PK part 1 |
| AUTH_TS | TIMESTAMP NOT NULL | `auth_timestamp` | TIMESTAMP NOT NULL | PK part 2 |
| AUTH_TYPE | CHAR(4) | `auth_type` | CHAR(4) | |
| CARD_EXPIRY_DATE | CHAR(4) | `card_expiry_date` | CHAR(4) | |
| MESSAGE_TYPE | CHAR(6) | `message_type` | CHAR(6) | |
| MESSAGE_SOURCE | CHAR(6) | `message_source` | CHAR(6) | |
| AUTH_ID_CODE | CHAR(6) | `auth_id_code` | CHAR(6) | |
| AUTH_RESP_CODE | CHAR(2) | `auth_resp_code` | CHAR(2) | |
| AUTH_RESP_REASON | CHAR(4) | `auth_resp_reason` | CHAR(4) | |
| PROCESSING_CODE | CHAR(6) | `processing_code` | CHAR(6) | |
| TRANSACTION_AMT | DECIMAL(12,2) | `transaction_amount` | DECIMAL(12,2) | |
| APPROVED_AMT | DECIMAL(12,2) | `approved_amount` | DECIMAL(12,2) | |
| MERCHANT_CATAGORY_CODE | CHAR(4) | `merchant_category_code` | CHAR(4) | |
| ACQR_COUNTRY_CODE | CHAR(3) | `acquirer_country_code` | CHAR(3) | |
| POS_ENTRY_MODE | SMALLINT | `pos_entry_mode` | SMALLINT | |
| MERCHANT_ID | CHAR(15) | `merchant_id` | CHAR(15) | |
| MERCHANT_NAME | VARCHAR(22) | `merchant_name` | VARCHAR(22) | |
| MERCHANT_CITY | CHAR(13) | `merchant_city` | CHAR(13) | |
| MERCHANT_STATE | CHAR(02) | `merchant_state` | CHAR(2) | |
| MERCHANT_ZIP | CHAR(09) | `merchant_zip` | CHAR(9) | |
| TRANSACTION_ID | CHAR(15) | `transaction_id` | CHAR(15) | |
| MATCH_STATUS | CHAR(1) | `match_status` | CHAR(1) | |
| AUTH_FRAUD | CHAR(1) | `auth_fraud` | CHAR(1) | |
| FRAUD_RPT_DATE | DATE | `fraud_report_date` | DATE | |
| ACCT_ID | DECIMAL(11) | `account_id` | BIGINT | |
| CUST_ID | DECIMAL(9) | `customer_id` | BIGINT | |

**Index:** `XAUTHFRD` → PostgreSQL composite PK on `(card_number, auth_timestamp)`.

**Kafka Integration:** In addition to PostgreSQL persistence, fraud events are published to `carddemo.auth.fraud` topic for real-time downstream processing (analytics, alerting).

### CARDDEMO.TRANSACTION_TYPE → `transaction_types`

| DB2 Column | DB2 Type | PostgreSQL Column | PostgreSQL Type | Notes |
|---|---|---|---|---|
| TR_TYPE | CHAR(2) NOT NULL | `type_code` | CHAR(2) NOT NULL | PK |
| TR_DESCRIPTION | VARCHAR(50) NOT NULL | `description` | VARCHAR(50) NOT NULL | |

**Index:** `XTRAN_TYPE` → PostgreSQL PK on `type_code`.

### CARDDEMO.TRANSACTION_TYPE_CATEGORY → `transaction_type_categories`

| DB2 Column | DB2 Type | PostgreSQL Column | PostgreSQL Type | Notes |
|---|---|---|---|---|
| TRC_TYPE_CODE | CHAR(2) NOT NULL | `type_code` | CHAR(2) NOT NULL | PK part 1, FK → `transaction_types.type_code` |
| TRC_TYPE_CATEGORY | CHAR(4) NOT NULL | `category_code` | CHAR(4) NOT NULL | PK part 2 |
| TRC_CAT_DATA | VARCHAR(50) NOT NULL | `category_data` | VARCHAR(50) NOT NULL | |

**Index:** `X_TRAN_TYPE_CATG` → PostgreSQL composite PK on `(type_code, category_code)`.
**FK:** `ON DELETE RESTRICT` preserved from DB2 DDL.

---

## 4. COBOL Program → Java Service Mapping

| COBOL Program | Type | Function | Java Replacement |
|---|---|---|---|
| **COPAUA0C** | CICS/IMS/MQ | Authorization decision processing | `AuthorizationStreamTopology` (Kafka Streams) |
| **COACCT01** | CICS/MQ | Account inquiry via MQ | `AccountInquiryConsumer` + `AccountInquiryProducer` |
| **CODATE01** | CICS/MQ | System date inquiry via MQ | Spring `@KafkaListener` on `carddemo.system.date` |
| **COPAUS0C** | CICS/IMS | Pending auth summary view | REST API + `PendingAuthSummaryRepository` |
| **COPAUS1C** | CICS/IMS | Pending auth detail view | REST API + `PendingAuthDetailRepository` |
| **COPAUS2C** | CICS/DB2 | Fraud logging | `FraudEventProducer` + Kafka consumer → PostgreSQL |
| **CBPAUP0C** | Batch/IMS | Batch purge expired auths | Spring Batch job with `@Scheduled` or Kafka trigger |
| **PAUDBLOD** | Batch/IMS | Load pending auth data | Spring Batch `FlatFileItemReader` → `JdbcBatchItemWriter` |
| **PAUDBUNL** | Batch/IMS | Unload pending auth data | Spring Batch `JdbcCursorItemReader` → `FlatFileItemWriter` |
| **COTRTLIC** | CICS/DB2 | Transaction type list | REST API + `TransactionTypeRepository` |
| **COTRTUPC** | CICS/DB2 | Transaction type update | REST API + `TransactionTypeRepository` |
| **COBTUPDT** | Batch/DB2 | Batch load transaction types | Spring Batch job |

---

## 5. VSAM File → PostgreSQL Table Mapping (Referenced by Integration Programs)

| VSAM File | DD Name | Key | Referenced By | PostgreSQL Table |
|---|---|---|---|---|
| ACCTDAT | ACCTDAT | Account ID (11 digits) | COPAUA0C, COACCT01, COPAUS0C, COPAUS1C | `accounts` |
| CARDDAT | CARDDAT | Card Number (16 chars) | COPAUA0C, COPAUS0C, COPAUS1C | `cards` |
| CCXREF | CCXREF | Card+Cust+Acct (36 bytes) | COPAUA0C, COPAUS0C, COPAUS1C | `card_xref` |
| CARDAIX | CARDAIX | Account AIX path | COPAUA0C | Index on `cards.account_id` |
| CXACAIX | CXACAIX | Account AIX path | COPAUS0C | Index on `card_xref.account_id` |
| CUSTDAT | CUSTDAT | Customer ID (9 digits) | COPAUA0C | `customers` |

---

## 6. Architectural Decisions

### Request-Reply Pattern Migration
The legacy MQ request-reply pattern (MQPUT request → MQGET wait → MQPUT reply
with correlation ID) is replaced by two approaches:

1. **Kafka Streams** (for authorization processing): Synchronous stream processing
   reads from `carddemo.auth.request` and writes to `carddemo.auth.reply`, providing
   low-latency processing similar to the MQ trigger-based flow.

2. **Kafka Request-Response** (for account/date inquiries): Uses `correlationId`
   headers in place of `MQMD-CORRELID`. Consumers filter responses by correlation ID.

### Exactly-Once Semantics
The legacy CICS SYNCPOINT + MQ persistent messaging guaranteed exactly-once
processing. The modernized architecture uses:
- Kafka Streams `exactly_once_v2` processing guarantee
- Idempotent producers (`enable.idempotence=true`)
- Manual-ack consumers (`AckMode.MANUAL_IMMEDIATE`)
- Transactional outbox pattern for database + Kafka consistency

### Batch-to-Streaming Migration
Legacy batch programs (CBPAUP0C, PAUDBLOD, PAUDBUNL, COBTUPDT) that used
IMS DLI checkpoint/restart can be migrated to:
- Spring Batch with configurable chunk-commit intervals (replacing DLI CHKP)
- Kafka-triggered batch jobs for event-driven scheduling
- Micro-batch Kafka consumers for near-real-time processing
