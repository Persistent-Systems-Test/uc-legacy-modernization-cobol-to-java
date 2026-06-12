# Batch Processing Migration Mapping

## JCL/COBOL → Spring Batch Correspondence

This document maps every JCL step and COBOL batch program to its Spring Batch equivalent,
covering the full daily and weekly processing chains.

---

## 1. Daily Transaction Processing Pipeline

### POSTTRAN.jcl → `DailyTransactionPostingJob`

| JCL Step | Program/Utility | Spring Batch Equivalent | Class |
|----------|----------------|------------------------|-------|
| STEP15 | CBTRN02C | `transactionPostingStep` (chunk) | `DailyTransactionPostingJobConfig` |
| — | DD DALYTRAN (input) | `FlatFileItemReader<DailyTransaction>` | `postingInputReader` bean |
| — | DD XREFFILE (lookup) | `JdbcTemplate` query in processor | `TransactionPostingProcessor` |
| — | DD ACCTFILE (update) | `JdbcTemplate` update in writer | `TransactionPostingWriter` |
| — | DD TRANFILE (output) | `JdbcTemplate` INSERT in writer | `TransactionPostingWriter` |
| — | DD DALYREJS (rejects) | Skip listener + reject file | Fault-tolerant step config |
| — | DD TCATBALF (update) | `JdbcTemplate` upsert in writer | `TransactionPostingWriter` |

**COBOL Paragraph → Java Method Mapping:**
- `1000-DALYTRAN-OPEN` → Job initialization (Spring managed)
- `1500-VALIDATE-TRAN` → `TransactionValidationProcessor.process()`
- `2000-POST-TRANSACTION` → `TransactionPostingProcessor.process()`
- `2500-WRITE-REJECT-REC` → Skip policy + skip listener
- `2700-UPDATE-TCATBAL` → `TransactionPostingWriter.updateTransactionCategoryBalance()`
- `2800-UPDATE-ACCOUNT-REC` → `TransactionPostingWriter.updateAccountBalance()`
- `2900-WRITE-TRANSACTION-FILE` → `TransactionPostingWriter.writeTransactionMaster()`
- `Z-GET-DB2-FORMAT-TIMESTAMP` → `LocalDateTime.now()` in processor

### Transaction Validation (pre-step)

| Original | Spring Batch Equivalent | Class |
|----------|------------------------|-------|
| CBTRN01C.cbl | `transactionValidationStep` (chunk) | `TransactionValidationJobConfig` |
| DD DALYTRAN (input) | `FlatFileItemReader<DailyTransaction>` | `dailyTransactionReader` bean |
| DD CUSTFILE (validate) | `JdbcTemplate` query | `TransactionValidationProcessor` |
| DD XREFFILE (validate) | `JdbcTemplate` query | `TransactionValidationProcessor` |
| DD CARDFILE (validate) | `JdbcTemplate` query | `TransactionValidationProcessor` |
| DD ACCTFILE (validate) | `JdbcTemplate` query | `TransactionValidationProcessor` |
| DD TRANFILE (dup check) | `JdbcTemplate` query | `TransactionValidationProcessor` |

---

## 2. Interest Calculation

### INTCALC.jcl → `InterestCalculationJob`

| JCL Step | Program/Utility | Spring Batch Equivalent | Class |
|----------|----------------|------------------------|-------|
| STEP15 | CBACT04C, PARM='2022071800' | `interestCalculationStep` (chunk) | `InterestCalculationJobConfig` |
| — | DD TCATBALF (input, sequential read) | `JdbcCursorItemReader<TransactionCategoryBalance>` | `tcatBalanceReader` bean |
| — | DD XREFFILE (lookup, random) | `JdbcTemplate` query in processor | `InterestCalculationProcessor` |
| — | DD ACCTFILE (lookup + update) | `JdbcTemplate` query/update | `InterestCalculationProcessor` + `InterestTransactionWriter` |
| — | DD DISCGRP (lookup, random) | `JdbcTemplate` query in processor | `InterestCalculationProcessor` |
| — | DD TRANSACT (output, sequential) | `JdbcTemplate` INSERT in writer | `InterestTransactionWriter` |
| — | JCL PARM | Job parameter `processingDate` | `JobParametersBuilder` |

**COBOL Paragraph → Java Method Mapping:**
- `1000-TCATBAL-PROCESS` → `InterestCalculationProcessor.process()`
- `1100-GET-DISCGRP-RATE` → `InterestCalculationProcessor.lookupInterestRate()`
- `2000-CALC-INTEREST` → Interest formula in `process()` method
- `2500-WRITE-TRANSACTION` → `InterestTransactionWriter.write()`
- `3000-UPDATE-ACCOUNT` → `InterestTransactionWriter` account update

---

## 3. Transaction Reporting

### TRANREPT.jcl → `TransactionReportJob`

| JCL Step | Program/Utility | Spring Batch Equivalent | Class |
|----------|----------------|------------------------|-------|
| STEP05R | REPROC (IDCAMS REPRO) | Not needed (data already in DB) | — |
| STEP05R | SORT (filter + sort by card) | SQL `ORDER BY` + `WHERE` clause | Reader query |
| STEP10R | CBTRN03C | `transactionReportStep` (chunk) | `TransactionReportJobConfig` |
| — | DD TRANFILE (input) | `FlatFileItemReader<Transaction>` | `transactionReportReader` bean |
| — | DD CARDXREF (lookup) | `JdbcTemplate` query in processor | `TransactionReportProcessor` |
| — | DD TRANTYPE (lookup) | `JdbcTemplate` query in processor | `TransactionReportProcessor` |
| — | DD TRANCATG (lookup) | `JdbcTemplate` query in processor | `TransactionReportProcessor` |
| — | DD DATEPARM (parameters) | Job parameter `reportDate` | `JobParametersBuilder` |
| — | DD TRANREPT (output, FB LRECL=133) | `FlatFileItemWriter<String>` | `reportWriter` bean |

---

## 4. Transaction Combine (Sort + Merge)

### COMBTRAN.jcl → `transactionCombineStep` (Tasklet)

| JCL Step | Program/Utility | Spring Batch Equivalent | Class |
|----------|----------------|------------------------|-------|
| STEP05R | SORT (merge 2 inputs, sort by TRAN-ID) | SQL INSERT ... NOT IN | `TransactionCombineTasklet` |
| — | DD SORTIN (concatenated: BKUP + SYSTRAN) | Source tables | — |
| — | DD SORTOUT (combined output) | Result in `transaction_master` | — |
| STEP10 | IDCAMS REPRO (load to VSAM) | Already in DB (no separate load) | — |

---

## 5. Customer Export

### CBEXPORT.jcl → `CustomerExportJob`

| JCL Step | Program/Utility | Spring Batch Equivalent | Class |
|----------|----------------|------------------------|-------|
| STEP01 | IDCAMS (DEFINE CLUSTER) | Schema DDL / table creation | `schema.sql` |
| STEP02 | CBEXPORT | `customerExportStep` (chunk) | `CustomerExportJobConfig` |
| — | DD CUSTFILE (input) | `JdbcCursorItemReader<Customer>` | `customerExportReader` bean |
| — | DD ACCTFILE (input) | Gathered in writer via JDBC | `CustomerExportProcessor` |
| — | DD XREFFILE (input) | Gathered in writer via JDBC | `CustomerExportProcessor` |
| — | DD TRANSACT (input) | Gathered in writer via JDBC | `CustomerExportProcessor` |
| — | DD CARDFILE (input) | Gathered in writer via JDBC | `CustomerExportProcessor` |
| — | DD EXPFILE (output, KSDS) | `FlatFileItemWriter<ExportRecord>` | `exportFileWriter` bean |

---

## 6. Customer Import

### CBIMPORT.jcl → `CustomerImportJob`

| JCL Step | Program/Utility | Spring Batch Equivalent | Class |
|----------|----------------|------------------------|-------|
| Main | CBIMPORT | `customerImportStep` (chunk) | `CustomerImportJobConfig` |
| — | DD EXPFILE (input) | `FlatFileItemReader<ExportRecord>` | `importFileReader` bean |
| — | DD CUSTOUT (output) | `JdbcTemplate` INSERT | `CustomerImportWriter` |
| — | DD ACCTOUT (output) | `JdbcTemplate` INSERT | `CustomerImportWriter` |
| — | DD XREFOUT (output) | `JdbcTemplate` INSERT | `CustomerImportWriter` |
| — | DD TRNXOUT (output) | `JdbcTemplate` INSERT | `CustomerImportWriter` |
| — | DD CARDOUT (output) | `JdbcTemplate` INSERT | `CustomerImportWriter` |
| — | DD ERROUT (errors) | Skip listener | Fault-tolerant config |

---

## 7. Statement Generation

### CREASTMT.JCL → `StatementGenerationJob`

| JCL Step | Program/Utility | Spring Batch Equivalent | Class |
|----------|----------------|------------------------|-------|
| DELDEF01 | IDCAMS (DELETE/DEFINE) | `StatementPreparationTasklet` | Tasklet step |
| STEP010 | SORT (by card+tran, OUTREC rearrange) | SQL VIEW with ORDER BY | `StatementPreparationTasklet` |
| STEP020 | IDCAMS REPRO (load to temp KSDS) | Already handled by VIEW | — |
| STEP030 | IEFBR14 (delete previous output) | Handled in preparation tasklet | — |
| STEP040 | CBSTM03A | `statementGenerationStep` (chunk) | `StatementGenerationJobConfig` |
| — | DD TRNXFILE (input) | `JdbcTemplate` query | `StatementGenerationProcessor` |
| — | DD XREFFILE (iterate cards) | `JdbcCursorItemReader<CardXref>` | `cardXrefReader` bean |
| — | DD ACCTFILE (lookup) | `JdbcTemplate` query | `StatementGenerationProcessor` |
| — | DD CUSTFILE (lookup) | `JdbcTemplate` query | `StatementGenerationProcessor` |
| — | DD STMTFILE (text output) | `FlatFileItemWriter<String>` | `statementWriter` bean |
| — | DD HTMLFILE (HTML output) | Future: separate HTML writer | — |
| — | CALL CBSTM03B (subroutine) | Inlined in processor | `StatementGenerationProcessor` |

---

## 8. Pending Authorization Purge

### CBPAUP0J (CA7 triggered) → `PendingAuthPurgeJob`

| Original | Spring Batch Equivalent | Class |
|----------|------------------------|-------|
| CBPAUP0C.cbl (IMS DLI) | `pendingAuthPurgeStep` (chunk) | `PendingAuthPurgeJobConfig` |
| DLI GU/GN (scan segments) | `JdbcCursorItemReader` with WHERE clause | `expiredAuthReader` bean |
| DLI DLET (delete segment) | `JdbcBatchItemWriter` with DELETE | `authPurgeWriter` bean |
| Expiration check | `PendingAuthPurgeProcessor.process()` | Additional validation |

---

## 9. Job Scheduling Mapping

### CA7 (CardDemo.ca7) → Spring @Scheduled

| CA7 Job Chain | Trigger | Spring Batch Schedule | Cron |
|--------------|---------|----------------------|------|
| CLOSEFIL → CBPAUP0J → POSTTRAN → WAITSTEP → OPENFIL | Daily 07:00 | `dailyProcessingChainJob` | `0 0 2 * * *` |
| CBPAUP0J (purge expired auths) | After CLOSEFIL | `pendingAuthPurgeJob` | `0 0 3 * * *` |
| CLOSEFIL → TRANTYPE → WAITSTEP → OPENFIL | Weekly | `weeklyProcessingChainJob` | `0 0 4 * * SAT` |

### Control-M (CardDemo.controlm) → Spring @Scheduled

| Control-M Folder | Jobs | Spring Batch Schedule | Cron |
|-----------------|------|----------------------|------|
| DAILY-TransactionBackup | CLOSEFIL → TRANBKP → WAITSTEP → OPENFIL | `transactionBackupStep` in daily chain | Part of daily |
| WEEKLY-TransactionTypesDBRefresh | MNTTRDB2 | `refreshTransactionTypesStep` | Part of weekly |
| WEEKLY-DisclosureGroupsRefresh (SA) | CLOSEFIL → DISCGRP → INTCALC → OPENFIL | `weeklyProcessingChainJob` | `0 0 4 * * SAT` |

---

## 10. Data Storage Mapping

### VSAM Files → Database Tables

| VSAM Dataset | Org | Key | Table | Primary Key |
|-------------|-----|-----|-------|-------------|
| CARDDEMO.CUSTDATA.VSAM.KSDS | KSDS | CUST-ID (9 digits) | `customer` | `customer_id` |
| CARDDEMO.ACCTDATA.VSAM.KSDS | KSDS | ACCT-ID (11 digits) | `account` | `account_id` |
| CARDDEMO.CARDXREF.VSAM.KSDS | KSDS | XREF-CARD-NUM (16 chars) | `card_xref` | `card_number` |
| CARDDEMO.CARDDATA.VSAM.KSDS | KSDS | CARD-NUM (16 chars) | `card` | `card_number` |
| CARDDEMO.TRANSACT.VSAM.KSDS | KSDS | TRANS-ID (16 chars) | `transaction_master` | `transaction_id` |
| CARDDEMO.TCATBALF.VSAM.KSDS | KSDS | ACCT+TYPE+CAT (17 chars) | `transaction_category_balance` | composite |
| CARDDEMO.DISCGRP.VSAM.KSDS | KSDS | GRP+TYPE+CAT (16 chars) | `disclosure_group` | composite |
| CARDDEMO.TRANTYPE.VSAM.KSDS | KSDS | TRAN-TYPE (2 chars) | `transaction_type` | `type_code` |
| CARDDEMO.TRANCATG.VSAM.KSDS | KSDS | TYPE+CAT (6 chars) | `transaction_category` | composite |
| CARDDEMO.DALYTRAN.PS | Sequential | — | Flat file input | — |
| CARDDEMO.DALYREJS(+1) | GDG/Seq | — | Flat file output | — |
| IMS DLI Pending Auth | Hierarchical | Segment key | `pending_authorization` | `authorization_id` |

### Sequential/GDG Files → Flat Files or DB

| Sequential Dataset | Purpose | Java Equivalent |
|-------------------|---------|----------------|
| CARDDEMO.DALYTRAN.PS | Daily transaction input | `data/input/dailytran.dat` |
| CARDDEMO.DALYREJS(+1) | Daily rejects (GDG) | `data/output/daily-rejects.dat` |
| CARDDEMO.TRANSACT.BKUP(+1) | Transaction backup (GDG) | `transaction_master_backup` table |
| CARDDEMO.SYSTRAN(+1) | System transactions (GDG) | `system_generated_transactions` table |
| CARDDEMO.TRANSACT.COMBINED(+1) | Combined output (GDG) | Merged into `transaction_master` |
| CARDDEMO.TRANREPT(+1) | Transaction report (GDG) | `data/output/transaction-report.txt` |
| CARDDEMO.STATEMNT.PS | Statement text | `data/output/statements.txt` |
| CARDDEMO.STATEMNT.HTML | Statement HTML | `data/output/statements.html` |
| CARDDEMO.EXPORT.DATA | Export VSAM | `data/output/customer-export.dat` |

---

## 11. Error Handling Mapping

| COBOL Pattern | Spring Batch Equivalent |
|--------------|------------------------|
| `PERFORM 9999-ABEND-PROGRAM` | Exception thrown → step failure |
| File status check (≠ '00') | `FaultTolerantStepBuilder.skip()` |
| `DISPLAY 'ERROR...'` | `Logger.error()` |
| `MOVE 12 TO APPL-RESULT` | Custom `ReturnCode` in step execution |
| GDG generation (+1) | Timestamped output files |
| COND=(0,NE) on subsequent steps | `Step.on("FAILED").end()` flow |

---

## 12. Technology Migration Summary

| Mainframe Technology | Java Equivalent |
|---------------------|----------------|
| COBOL batch programs | Spring Batch `ItemProcessor` / `ItemWriter` |
| JCL (job control) | Spring Batch `Job` / `Step` configuration |
| VSAM KSDS (indexed) | PostgreSQL tables with primary keys |
| VSAM ESDS (sequential) | Sequential file I/O or append-only tables |
| SORT utility | SQL `ORDER BY` or Java `Comparator` |
| IDCAMS REPRO | SQL `INSERT INTO ... SELECT` |
| IDCAMS DEFINE/DELETE | DDL `CREATE TABLE` / `DROP TABLE` |
| IEFBR14 (no-op/delete) | Tasklet for cleanup |
| GDG (generation data group) | Timestamped files or versioned tables |
| CA7 job scheduling | Spring `@Scheduled` with cron |
| Control-M job dependencies | Spring Batch `Job` with sequential steps |
| IMS DLI (hierarchical DB) | JDBC with relational tables |
| DB2 (relational) | PostgreSQL via Spring JDBC |
| COMP / COMP-3 | `BigDecimal` (Java) |
| PIC 9(n)V99 | `BigDecimal` with scale 2 |
| PIC X(n) | `String` |
| File status codes | Exception handling + skip policies |
