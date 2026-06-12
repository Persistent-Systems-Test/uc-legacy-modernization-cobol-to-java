# Data Migration: VSAM/IMS/DB2 → PostgreSQL

## Overview

This document describes the mapping decisions made when migrating the CardDemo mainframe
application's data layer from COBOL/CICS/VSAM/IMS/DB2 to Java 17 + PostgreSQL.

---

## Source Systems

| Source System | Storage Type | Access Method |
|---|---|---|
| VSAM KSDS | Key-Sequenced Data Sets | COBOL READ/WRITE/REWRITE |
| VSAM KSDS + AIX | Alternate Index | COBOL READ via AIX path |
| IMS DB (HIDAM) | Hierarchical Database | DL/I calls (GU/GN/ISRT/DLET) |
| DB2 | Relational (z/OS) | Embedded SQL in COBOL |

---

## COBOL PIC Type → Java/PostgreSQL Mapping

| COBOL PIC | Java Type | PostgreSQL Type | Notes |
|---|---|---|---|
| PIC 9(n) where n ≤ 9 | `int` | `INTEGER` | Unsigned numeric |
| PIC 9(n) where n > 9 | `long` | `BIGINT` | Large unsigned numeric |
| PIC S9(n)V99 | `BigDecimal` | `DECIMAL(15,2)` | Signed with 2 decimal places |
| PIC S9(n)V99 COMP-3 | `BigDecimal` | `DECIMAL(15,2)` | Packed decimal → same mapping |
| PIC S9(n) COMP | `int`/`long` | `INTEGER`/`BIGINT` | Binary integer |
| PIC X(n) | `String` | `VARCHAR(n)` or `CHAR(n)` | Alphanumeric |
| PIC X(10) (date) | `LocalDate` | `DATE` | Format: YYYY-MM-DD |
| PIC X(26) (timestamp) | `LocalDateTime` | `TIMESTAMP` | Format: YYYY-MM-DD-HH.MM.SS.ffffff |

### Financial Amount Convention

All financial amounts (balances, transaction amounts, credit limits) use:
- **Java**: `BigDecimal` (never `float`/`double`)
- **PostgreSQL**: `DECIMAL(15,2)` — 15 total digits, 2 decimal places

This provides a range of ±9,999,999,999,999.99 which exceeds the original COBOL
`PIC S9(10)V99` range of ±9,999,999,999.99.

---

## Table Mapping (VSAM → PostgreSQL)

### Core Entities

| VSAM File / Copybook | RECLN | KSDS Key | PostgreSQL Table | Primary Key |
|---|---|---|---|---|
| CVACT01Y.cpy (Account) | 300 | ACCT-ID | `accounts` | `account_id BIGINT` |
| CVACT02Y.cpy (Card) | 150 | CARD-NUM | `cards` | `card_number CHAR(16)` |
| CVACT03Y.cpy (Card XREF) | 50 | XREF-CARD-NUM | `card_account_xref` | `card_number CHAR(16)` |
| CVCUS01Y.cpy (Customer) | 500 | CUST-ID | `customers` | `customer_id INTEGER` |
| CSUSR01Y.cpy (User Security) | 80 | SEC-USR-ID | `user_security` | `user_id VARCHAR(8)` |

### Transaction Entities

| VSAM File / Copybook | RECLN | KSDS Key | PostgreSQL Table | Primary Key |
|---|---|---|---|---|
| CVTRA05Y.cpy (Transaction) | 350 | TRAN-ID | `transactions` | `transaction_id CHAR(16)` |
| CVTRA06Y.cpy (Daily Tran) | 350 | DALYTRAN-ID | `daily_transactions` | `(transaction_id, batch_date)` |
| CVTRA01Y.cpy (Cat Balance) | 50 | composite | `transaction_category_balances` | `(account_id, type_code, category_code)` |
| CVTRA02Y.cpy (Disclosure) | 50 | composite | `disclosure_groups` | `(account_group_id, transaction_type_code, transaction_category_code)` |
| CVTRA03Y.cpy (Tran Type) | 60 | TRAN-TYPE | `transaction_types` | `type_code CHAR(2)` |
| CVTRA04Y.cpy (Tran Cat) | 60 | composite | `transaction_type_categories` | `(type_code, category_code)` |

### IMS/DB2 Entities

| Source | PostgreSQL Table | Primary Key | Notes |
|---|---|---|---|
| IMS DBPAUTP0 — PAUTSUM0 | `pending_auth_summary` | `account_id` | Root segment → row per account |
| IMS DBPAUTP0 — PAUTDTL1 | `pending_auth_details` | `id (BIGSERIAL)` | Child segment → row per auth |
| DB2 AUTHFRDS | `auth_fraud_records` | `(card_number, auth_timestamp)` | Direct column mapping |
| DB2 TRANSACTION_TYPE | `transaction_types` | `type_code` | Merged with VSAM CVTRA03Y |
| DB2 TRANSACTION_TYPE_CATEGORY | `transaction_type_categories` | `(type_code, category_code)` | Merged with VSAM CVTRA04Y |

---

## Normalization Decisions

### 1. VSAM Flat Records → Relational Tables

VSAM files are flat fixed-length records with no referential integrity.
The PostgreSQL schema introduces:

- **Foreign keys** between `cards` → `accounts`, `card_account_xref` → all three entities
- **Proper indexes** on query-path columns (replacing VSAM alternate indexes)
- **Audit columns** (`created_at`, `updated_at`) for temporal tracking

### 2. IMS Hierarchical → Relational

The IMS HIDAM database (DBPAUTP0) with root/child hierarchy maps to:

```
IMS:   PAUTSUM0 (root, key=ACCNTID) → PAUTDTL1 (child, key=PAUT9CTS)
PG:    pending_auth_summary (PK=account_id) ← pending_auth_details (FK=account_id)
```

The parent-child relationship is expressed via a foreign key with `ON DELETE CASCADE`,
preserving the IMS semantics where deleting a root deletes all dependents.

### 3. DB2 Tables → PostgreSQL (Direct Migration)

DB2 tables (AUTHFRDS, TRANSACTION_TYPE, TRANSACTION_TYPE_CATEGORY) map nearly 1:1
to PostgreSQL with minor type adjustments:
- `DECIMAL(12,2)` → `DECIMAL(15,2)` (expanded precision for headroom)
- `SMALLINT` → `SMALLINT` (unchanged)
- DB2 `CHAR(n)` / `VARCHAR(n)` → PostgreSQL `CHAR(n)` / `VARCHAR(n)`

### 4. VSAM FILLER Fields

COBOL FILLER fields (padding to fixed record length) are **not migrated**.
These existed solely for VSAM fixed-record-length requirements and have no
business meaning.

### 5. Composite Keys

VSAM files with composite keys (CVTRA01Y, CVTRA02Y, CVTRA04Y) retain their
composite primary keys in PostgreSQL, implemented via `@IdClass` in JPA.

### 6. User Security — Password Handling

The original `SEC-USR-PWD PIC X(08)` stored plaintext 8-character passwords.
The PostgreSQL schema uses `password_hash VARCHAR(255)` to store properly
hashed credentials (bcrypt/argon2). Migration requires a one-time password
reset or hash-on-first-login strategy.

### 7. Daily Transactions — Partitioning Strategy

`daily_transactions` uses a composite PK `(transaction_id, batch_date)` to
support future PostgreSQL declarative partitioning by `batch_date`. This enables
efficient batch purging of historical daily records.

---

## Java Layer Architecture

```
com.carddemo.model/   — Java 17 record classes (immutable DTOs)
com.carddemo.entity/  — JPA/Hibernate entity classes (mutable, lifecycle-managed)
```

### Records (DTOs)
- Immutable value objects using Java 17 `record` keyword
- Used for service layer data transfer and API responses
- Include sealed interfaces for type-safe discriminated unions
  (e.g., `UserType` → `AdminUser | RegularUser`, `ExportData` → sealed variants)

### Entities (JPA)
- Mutable classes with JPA annotations for persistence
- Include `@PrePersist` / `@PreUpdate` lifecycle callbacks for audit timestamps
- Lazy-loading relationships via `FetchType.LAZY`
- Composite keys via `@IdClass` pattern

---

## Migration Sequence

The Flyway migrations execute in order:

1. **V1__create_core_tables.sql** — customers, accounts, cards, card_account_xref, user_security
2. **V2__create_transaction_tables.sql** — transaction_types, transaction_type_categories,
   transactions, daily_transactions, transaction_category_balances, disclosure_groups
3. **V3__create_authorization_tables.sql** — pending_auth_summary, pending_auth_details,
   auth_fraud_records

This ordering ensures FK dependencies are satisfied (e.g., `cards` references `accounts`,
`transactions` references `cards` and `transaction_types`).

---

## Data Migration Steps (Runtime)

1. **Extract** VSAM data via COBOL UNLOAD utilities or IDCAMS REPRO
2. **Transform** fixed-length records to CSV/JSON using copybook layouts
3. **Load** into PostgreSQL via Flyway data migrations or bulk COPY commands
4. **Verify** row counts and checksums against source
5. **Hash passwords** — generate bcrypt hashes for migrated user credentials
6. **Validate** referential integrity (all FKs resolve)
