# CardDemo Regression Test Mapping

## Overview

This document maps each original COBOL program to its corresponding Java test class, with a
coverage matrix showing which business rules are validated by the test framework.

## COBOL Program → Java Test Class Mapping

### Online CICS Programs (17 programs, 17 BMS maps)

| COBOL Program | BMS Map | CICS Transaction | Function | Java Test Class | Test Methods |
|---|---|---|---|---|---|
| `COSGN00C.cbl` | `COSGN00.bms` | CC00 | Sign-on / Authentication | `RestApiValidationTest.SignOnAuthTests` | `validCredentialsReturnToken`, `invalidCredentialsReturnError`, `userTypeDeterminesRole` |
| `COMEN01C.cbl` | `COMEN01.bms` | CC01 | Main Menu Navigation | `RestApiValidationTest` | Menu routing validated via endpoint mapping |
| `COACTVWC.cbl` | `COACTVW.bms` | CC02 | Account View | `RestApiValidationTest.AccountCrudTests` | `viewAccountById`, `viewNonExistentAccount` |
| `COACTUPC.cbl` | `COACTUP.bms` | CC03 | Account Update | `RestApiValidationTest.AccountCrudTests` | `updateAccount` |
| `COCRDLIC.cbl` | `COCRDLI.bms` | CC04 | Card List | `RestApiValidationTest.CardListSearchTests` | `listCardsByAccountPaginated`, `paginationTotalCount` |
| `COCRDSLC.cbl` | `COCRDSL.bms` | CC05 | Card Search | `RestApiValidationTest.CardListSearchTests` | `searchCardsByPartialNumber` |
| `COCRDUPC.cbl` | `COCRDUP.bms` | CC06 | Card Update | `RestApiValidationTest.CardListSearchTests` | Card update validated via CRUD operations |
| `COTRN00C.cbl` | `COTRN00.bms` | CC07 | Transaction Menu | `RestApiValidationTest.TransactionOperationTests` | Transaction routing and navigation |
| `COTRN01C.cbl` | `COTRN01.bms` | CC08 | Transaction List | `RestApiValidationTest.TransactionOperationTests` | `listTransactionsByAccount` |
| `COTRN02C.cbl` | `COTRN02.bms` | CC09 | Transaction View/Add | `RestApiValidationTest.TransactionOperationTests` | `viewTransactionDetail`, `addTransaction` |
| `COBIL00C.cbl` | `COBIL00.bms` | CC10 | Bill Payment | `RestApiValidationTest.BillPaymentTests` | `billPaymentReducesBalance`, `billPaymentCreatesTransaction`, `paymentExceedingBalanceRejected` |
| `CORPT00C.cbl` | `CORPT00.bms` | CC11 | Report Menu | `BatchJobValidationTest.ReportGenerationTests` | Report initiation |
| `COADM01C.cbl` | `COADM01.bms` | CC12 | Admin Menu | `RestApiValidationTest.UserManagementTests` | `adminOnlyAccess` |
| `COUSR00C.cbl` | `COUSR00.bms` | CC13 | User List | `RestApiValidationTest.UserManagementTests` | `listUsers` |
| `COUSR01C.cbl` | `COUSR01.bms` | CC14 | User Add | `RestApiValidationTest.UserManagementTests` | `addUser`, `duplicateUserRejected` |
| `COUSR02C.cbl` | `COUSR02.bms` | CC15 | User Update | `RestApiValidationTest.UserManagementTests` | `updateUser` |
| `COUSR03C.cbl` | `COUSR03.bms` | CC16 | User Delete | `RestApiValidationTest.UserManagementTests` | `deleteUser` |

### Batch COBOL Programs (14 programs)

| COBOL Program | Function | Scheduler | Java Test Class | Test Methods |
|---|---|---|---|---|
| `CBTRN01C.cbl` | Daily Transaction Posting | CA7: CBPAUP0J | `BatchJobValidationTest.DailyPostingTests` | `allTransactionsProcessed`, `transactionAmountsValid`, `transactionTypeCodesValid`, `postedTransactionsUpdateBalances`, `rejectedTransactionsIdentified`, `batchJobChainOrder` |
| `CBTRN02C.cbl` | Transaction Interest Calculation | CA7: triggered by CBTRN01C | `BatchJobValidationTest.InterestCalculationTests` | `disclosureGroupsLoaded`, `interestRateLookup`, `interestCalculationFormula`, `interestPerCategoryComputed`, `interestAmountsNonNegative` |
| `CBTRN03C.cbl` | Transaction Detail Report | CA7/Control-M | `BatchJobValidationTest.ReportGenerationTests` | `reportHeaderFields`, `reportEnrichesWithLookups`, `reportCrossReferencesCards`, `reportOutputFormat`, `reportGroupsByType` |
| `CBACT01C.cbl` | Account File Processing | CA7 | `DataMigrationValidationTest`, `BatchJobValidationTest` | Account record validation |
| `CBACT02C.cbl` | Account Data Extract | CA7 | `DataMigrationValidationTest` | Account data export validation |
| `CBACT03C.cbl` | Account Reporting | CA7 | `BatchJobValidationTest.ReportGenerationTests` | Account report structure |
| `CBACT04C.cbl` | Account Interest Processing | CA7 | `BatchJobValidationTest.InterestCalculationTests` | Interest amount calculations |
| `CBCUS01C.cbl` | Customer File Processing | CA7 | `DataMigrationValidationTest` | Customer record migration |
| `CBSTM03A.CBL` | Statement Generation (Part A) | CA7 | `BatchJobValidationTest` | Statement data preparation |
| `CBSTM03B.CBL` | Statement Generation (Part B) | CA7 | `BatchJobValidationTest` | Statement formatting |
| `CBEXPORT.cbl` | Data Export Utility | Manual | `DataMigrationValidationTest` | Export format validation |
| `CBIMPORT.cbl` | Data Import Utility | Manual | `DataMigrationValidationTest` | Import/load validation |
| `COBSWAIT.cbl` | Batch Wait (ASM timer) | CA7: WAITSTEP | `BatchJobValidationTest.DailyPostingTests` | `batchJobChainOrder` |
| `CSUTLDTC.cbl` | Date Conversion Utility | Called by others | Implicitly tested | Date format handling |

### Utility/Shared Programs

| COBOL Copybook | Function | Java Test Class | Coverage |
|---|---|---|---|
| `CVACT01Y.cpy` | Account Record Layout (RECLN 300) | `DataMigrationValidationTest` | Field mapping, precision |
| `CVACT02Y.cpy` | Card Record Layout (RECLN 150) | `DataMigrationValidationTest` | Field mapping |
| `CVACT03Y.cpy` | Card Xref Layout (RECLN 50) | `DataMigrationValidationTest` | Referential integrity |
| `CVCUS01Y.cpy` | Customer Record Layout (RECLN 500) | `DataMigrationValidationTest` | Field mapping |
| `CVTRA05Y.cpy` | Transaction Record Layout (RECLN 350) | `DataMigrationValidationTest`, `BatchJobValidationTest` | Field mapping, amounts |
| `CVTRA01Y.cpy` | Category Balance Layout (RECLN 50) | `DataMigrationValidationTest` | Balance precision |
| `CVTRA02Y.cpy` | Disclosure Group Layout (RECLN 50) | `BatchJobValidationTest` | Interest rate lookup |
| `CVTRA03Y.cpy` | Transaction Type Layout (RECLN 60) | `DataMigrationValidationTest` | Reference data |
| `CVTRA04Y.cpy` | Transaction Category Layout (RECLN 60) | `DataMigrationValidationTest` | Reference data |
| `CSUSR01Y.cpy` | User Security Layout (RECLN 80) | `RestApiValidationTest` | Auth, CRUD |
| `CVCRD01Y.cpy` | Card Work Areas | `RestApiValidationTest` | Card operations |

## VSAM File → PostgreSQL Table Mapping

| VSAM File (CSD) | VSAM Type | PostgreSQL Table | Test Class |
|---|---|---|---|
| `ACCTDAT` | KSDS (key: ACCT-ID) | `accounts` | `DataMigrationValidationTest.RecordCountTests`, `.KeyFieldTests`, `.FinancialPrecisionTests` |
| `CARDDAT` | KSDS (key: CARD-NUM) | `cards` | `DataMigrationValidationTest.RecordCountTests`, `.KeyFieldTests` |
| `CARDAIX` | AIX path (CARDDAT by ACCT-ID) | `cards` (idx: acct_id) | `RestApiValidationTest.CardListSearchTests` |
| `CCXREF` | KSDS (key: XREF-CARD-NUM) | `card_xrefs` | `DataMigrationValidationTest.ReferentialIntegrityTests` |
| `CXACAIX` | AIX path (CCXREF by ACCT-ID) | `card_xrefs` (idx: acct_id) | `RestApiValidationTest.TransactionOperationTests` |
| `CUSTDAT` | KSDS (key: CUST-ID) | `customers` | `DataMigrationValidationTest.RecordCountTests`, `.KeyFieldTests` |
| `TRANSACT` | KSDS (key: TRAN-ID) | `transactions` | `DataMigrationValidationTest.RecordCountTests`, `.FinancialPrecisionTests` |
| `USRSEC` | KSDS (key: SEC-USR-ID) | `users` | `RestApiValidationTest.SignOnAuthTests`, `.UserManagementTests` |
| `TRANTYPE` | KSDS (key: TRAN-TYPE) | `transaction_types` | `DataMigrationValidationTest.RecordCountTests`, `.KeyFieldTests` |
| `TRANCATG` | KSDS (key: TYPE-CD + CAT-CD) | `transaction_categories` | `DataMigrationValidationTest.RecordCountTests` |
| `DISCGRP` | KSDS (key: GRP-ID + TYPE + CAT) | `disclosure_groups` | `BatchJobValidationTest.InterestCalculationTests` |
| `TCATBAL` | KSDS (key: ACCT + TYPE + CAT) | `transaction_category_balances` | `DataMigrationValidationTest.FinancialPrecisionTests` |

## MQ/IMS → Kafka Topic Mapping

| MQ Queue / IMS Resource | Direction | Kafka Topic | Test Class |
|---|---|---|---|
| Authorization Request Queue | Producer (MQ PUT) | `carddemo.auth.request` | `IntegrationEventValidationTest.AuthorizationFlowTests` |
| Authorization Reply Queue | Consumer (MQ GET) | `carddemo.auth.reply` | `IntegrationEventValidationTest.AuthorizationFlowTests` |
| IMS Transaction Log | Producer | `carddemo.fraud.events` | `IntegrationEventValidationTest.FraudEventTests` |
| Account Inquiry Request (CDRA) | Producer | `carddemo.account.inquiry.request` | `IntegrationEventValidationTest.AccountInquiryTests` |
| Account Inquiry Response (CDRA) | Consumer | `carddemo.account.inquiry.response` | `IntegrationEventValidationTest.AccountInquiryTests` |

## Batch Job Chain Mapping

### CA7 Schedule (app/scheduler/CardDemo.ca7)
```
CLOSEFIL → CBPAUP0J (post transactions) → TRANBKP → WAITSTEP → OPENFIL
```

### Control-M Schedule (app/scheduler/CardDemo.controlm)
```
CLOSEFIL → TRANBKP → WAITSTEP → OPENFIL → CBACT01J → CBACT02J → ...
```

### Spring Batch Equivalent
```
closeFilesStep → postTransactionsStep → backupTransactionsStep → waitStep → openFilesStep
```

Validated in: `BatchJobValidationTest.DailyPostingTests.batchJobChainOrder`

## Business Rule Coverage Matrix

| Business Rule | COBOL Source | Java Test | Validated |
|---|---|---|---|
| User authentication (ID + password) | COSGN00C | `SignOnAuthTests` | ✓ |
| Role-based access (Admin vs User) | COSGN00C, COADM01C | `SignOnAuthTests`, `UserManagementTests` | ✓ |
| Account balance precision (2 decimal places) | CVACT01Y (S9(10)V99) | `FinancialPrecisionTests` | ✓ |
| Credit limit enforcement | COBIL00C | `BillPaymentTests` | ✓ |
| Card → Account cross-reference | CCXREF | `ReferentialIntegrityTests` | ✓ |
| Transaction type validation | CBTRN01C, TRANTYPE | `DailyPostingTests` | ✓ |
| Daily interest calculation | CBTRN02C, CBACT04C, DISCGRP | `InterestCalculationTests` | ✓ |
| Transaction detail report format | CBTRN03C (FBA 133) | `ReportGenerationTests` | ✓ |
| Bill payment (debit + transaction record) | COBIL00C | `BillPaymentTests` | ✓ |
| Reject invalid cards (not in CCXREF) | CBTRN01C | `DailyPostingTests` | ✓ |
| Batch job ordering (CLOSEFIL → OPENFIL) | CA7, Control-M | `DailyPostingTests` | ✓ |
| CRUD operations on users | COUSR00C-03C | `UserManagementTests` | ✓ |
| Card list pagination (CICS browse) | COCRDLIC | `CardListSearchTests` | ✓ |
| Card search by prefix | COCRDSLC | `CardListSearchTests` | ✓ |
| Authorization request/reply (MQ) | Optional ext. | `AuthorizationFlowTests` | ✓ |
| Fraud event logging (IMS) | Optional ext. | `FraudEventTests` | ✓ |
| Account inquiry via messaging (CDRA) | Optional ext. | `AccountInquiryTests` | ✓ |
| Financial amount precision (S9V99 → DECIMAL) | All copybooks | `FinancialPrecisionTests` | ✓ |
| COBOL signed numeric (overpunch) decoding | VSAM data | `TestFixtureLoader` + fixtures | ✓ |
| Data type mapping (PIC → SQL types) | All copybooks | `DataTypeMappingTests` | ✓ |

## Performance Benchmark Coverage

| Benchmark | COBOL Equivalent | Java Test | Target |
|---|---|---|---|
| Transaction posting throughput | CBTRN01C batch runtime | `BatchJobThroughputBenchmark.dailyTransactionPosting` | ≥ 1000 records/sec |
| Interest calculation throughput | CBTRN02C/CBACT04C | `BatchJobThroughputBenchmark.interestCalculation` | ≥ 5000 records/sec |
| Account processing throughput | CBACT01C | `BatchJobThroughputBenchmark.accountFileProcessing` | ≥ 2000 records/sec |
| Account view latency | COACTVWC CICS response | `RestApiLatencyBenchmark.accountViewById` | p99 < 200ms |
| Card list latency | COCRDLIC CICS response | `RestApiLatencyBenchmark.cardListPaginated` | p99 < 200ms |
| Card search latency | COCRDSLC CICS response | `RestApiLatencyBenchmark.cardSearchByPrefix` | p99 < 200ms |
| User auth latency | COSGN00C CICS response | `RestApiLatencyBenchmark.userAuthLookup` | p99 < 200ms |
| Kafka producer throughput | MQ PUT rate | `KafkaMessageThroughputBenchmark.producerThroughput` | ≥ 5000 msg/sec |
| Kafka consumer throughput | MQ GET rate | `KafkaMessageThroughputBenchmark.consumerThroughput` | ≥ 5000 msg/sec |
| Kafka sync send latency | MQ PUT+confirm | `KafkaMessageThroughputBenchmark.synchronousProduceSend` | p99 < 50ms |

## Test Data Fixtures

All fixtures are parsed from the original COBOL sample data files in `app/data/ASCII/`:

| Source File | Record Layout | Fixture (JSON) | Fixture (CSV) | Record Count |
|---|---|---|---|---|
| `acctdata.txt` | CVACT01Y (RECLN 300) | `accounts.json` | `accounts.csv` | 50 |
| `carddata.txt` | CVACT02Y (RECLN 150) | `cards.json` | `cards.csv` | 50 |
| `cardxref.txt` | CVACT03Y (RECLN 50) | `card_xrefs.json` | `card_xrefs.csv` | 36 |
| `custdata.txt` | CVCUS01Y (RECLN 500) | `customers.json` | `customers.csv` | 50 |
| `dailytran.txt` | CVTRA05Y (RECLN 350) | `daily_transactions.json` | `daily_transactions.csv` | 300 |
| `trantype.txt` | CVTRA03Y (RECLN 60) | `transaction_types.json` | `transaction_types.csv` | 7 |
| `trancatg.txt` | CVTRA04Y (RECLN 60) | `transaction_categories.json` | `transaction_categories.csv` | 18 |
| `discgrp.txt` | CVTRA02Y (RECLN 50) | `disclosure_groups.json` | `disclosure_groups.csv` | 51 |
| `tcatbal.txt` | CVTRA01Y (RECLN 50) | `transaction_category_balances.json` | `transaction_category_balances.csv` | 50 |
