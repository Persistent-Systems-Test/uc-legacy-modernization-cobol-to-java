# CardDemo Navigation Mapping: CICS XCTL/RETURN → REST API Call Sequences

## Overview

The original CardDemo application uses CICS pseudo-conversational programming with
`EXEC CICS XCTL` (transfer control) and `EXEC CICS RETURN TRANSID` (return with next
transaction ID) to navigate between programs. Each program owns a BMS screen (map)
and communicates state via the `CARDDEMO-COMMAREA` (COCOM01Y.cpy).

The modernized REST API replaces this with stateless JWT-authenticated HTTP calls.
Navigation state previously stored in the COMMAREA is now managed client-side or
passed as request parameters.

---

## CICS Transaction / Program Mapping

| CICS Trans ID | COBOL Program | Function               | REST API Replacement                  |
|---------------|---------------|------------------------|---------------------------------------|
| CC00          | COSGN00C      | Sign-on                | `POST /api/v1/auth/login`             |
| CM00          | COMEN01C      | User Main Menu         | Client-side routing (JWT role=USER)   |
| CA00          | COADM01C      | Admin Main Menu        | Client-side routing (JWT role=ADMIN)  |
| CA01          | COACTVWC      | Account View           | `GET /api/v1/accounts/{id}`           |
| CA02          | COACTUPC      | Account Update         | `PUT /api/v1/accounts/{id}`           |
| CC01          | COCRDLIC      | Card List              | `GET /api/v1/cards`                   |
| CC02          | COCRDSLC      | Card Search            | `GET /api/v1/cards?accountId=&cardNumber=` |
| CC03          | COCRDUPC      | Card Update            | `PUT /api/v1/cards/{cardNum}`         |
| CT00          | COTRN00C      | Transaction List       | `GET /api/v1/transactions`            |
| CT01          | COTRN01C      | Transaction View       | `GET /api/v1/transactions/{id}`       |
| CT02          | COTRN02C      | Transaction Add        | `POST /api/v1/transactions`           |
| CB00          | COBIL00C      | Bill Payment           | `POST /api/v1/billing/pay`            |
| CR00          | CORPT00C      | Report Submission      | `POST /api/v1/reports/generate`       |
| CU00          | COUSR00C      | User List (Admin)      | `GET /api/v1/admin/users`             |
| CU01          | COUSR01C      | User Add (Admin)       | `POST /api/v1/admin/users`            |
| CU02          | COUSR02C      | User Update (Admin)    | `PUT /api/v1/admin/users/{userId}`    |
| CU03          | COUSR03C      | User Delete (Admin)    | `DELETE /api/v1/admin/users/{userId}` |

---

## Navigation Flows

### 1. Sign-on Flow (COSGN00C → COMEN01C / COADM01C)

**CICS Flow:**
```
Terminal → CC00 (COSGN00C)
  ├─ ENTER key → READ USRSEC, validate credentials
  │   ├─ SEC-USR-TYPE = 'U' → XCTL PROGRAM('COMEN01C') COMMAREA(...)
  │   └─ SEC-USR-TYPE = 'A' → XCTL PROGRAM('COADM01C') COMMAREA(...)
  └─ PF3 → "Thank you" message, CICS RETURN (end session)
```

**REST Flow:**
```
Client → POST /api/v1/auth/login { userId, password }
  ├─ 200 OK → { token, userType: "USER"|"ADMIN" }
  │   ├─ userType="USER"  → Client navigates to user menu
  │   └─ userType="ADMIN" → Client navigates to admin menu
  └─ 401 → { error: "Wrong Password" | "User not found" }

Client → POST /api/v1/auth/logout (with Bearer token)
  └─ 200 OK → { message: "Thank you for using CardDemo" }
```

### 2. User Menu Navigation (COMEN01C → various programs)

**CICS Flow (COMEN02Y.cpy menu options):**
```
COMEN01C receives option number (1-11), then:
  MOVE WS-TRANID TO CDEMO-FROM-TRANID
  MOVE WS-PGMNAME TO CDEMO-FROM-PROGRAM
  MOVE ZEROS TO CDEMO-PGM-CONTEXT
  XCTL PROGRAM(CDEMO-MENU-OPT-PGMNAME(WS-OPTION)) COMMAREA(...)
```

| Option | Menu Text               | XCTL Target  | REST Equivalent                                |
|--------|-------------------------|--------------|------------------------------------------------|
| 1      | Account View            | COACTVWC     | `GET /api/v1/accounts/{id}`                    |
| 2      | Account Update          | COACTUPC     | `PUT /api/v1/accounts/{id}`                    |
| 3      | Credit Card List        | COCRDLIC     | `GET /api/v1/cards`                            |
| 4      | Credit Card View        | COCRDSLC     | `GET /api/v1/cards?...` + `GET /cards/{num}`   |
| 5      | Credit Card Update      | COCRDUPC     | `PUT /api/v1/cards/{cardNum}`                  |
| 6      | Transaction List        | COTRN00C     | `GET /api/v1/transactions`                     |
| 7      | Transaction View        | COTRN01C     | `GET /api/v1/transactions/{id}`                |
| 8      | Transaction Add         | COTRN02C     | `POST /api/v1/transactions`                    |
| 9      | Transaction Reports     | CORPT00C     | `POST /api/v1/reports/generate`                |
| 10     | Bill Payment            | COBIL00C     | `POST /api/v1/billing/pay`                     |
| 11     | Pending Auth View       | COPAUS0C     | (Future: authorization extension)              |

**REST Flow:**
```
Client (authenticated with JWT, role=USER):
  → Directly calls the appropriate API endpoint
  → No menu intermediary needed — API endpoints are independently callable
  → Client maintains navigation state (current view, selected IDs)
```

### 3. Admin Menu Navigation (COADM01C → user management)

**CICS Flow (COADM02Y.cpy admin options):**
```
COADM01C receives option number (1-6), then:
  XCTL PROGRAM(CDEMO-ADMIN-OPT-PGMNAME(WS-OPTION)) COMMAREA(...)
```

| Option | Menu Text                          | XCTL Target  | REST Equivalent                         |
|--------|------------------------------------|--------------|-----------------------------------------|
| 1      | User List (Security)               | COUSR00C     | `GET /api/v1/admin/users`               |
| 2      | User Add (Security)                | COUSR01C     | `POST /api/v1/admin/users`              |
| 3      | User Update (Security)             | COUSR02C     | `PUT /api/v1/admin/users/{userId}`      |
| 4      | User Delete (Security)             | COUSR03C     | `DELETE /api/v1/admin/users/{userId}`   |
| 5      | Transaction Type List/Update (Db2) | COTRTLIC     | (Future: DB2 extension)                 |
| 6      | Transaction Type Maintenance (Db2) | COTRTUPC     | (Future: DB2 extension)                 |

### 4. Transaction List → View Drill-Down (COTRN00C → COTRN01C)

**CICS Flow:**
```
COTRN00C: Display paginated transaction list
  ├─ User enters 'S' next to a transaction
  │   → MOVE TRAN-ID TO CDEMO-CT00-TRN-SELECTED
  │   → XCTL PROGRAM('COTRN01C') COMMAREA(...)
  ├─ PF7 → Previous page (READPREV on TRANSACT VSAM)
  ├─ PF8 → Next page (READNEXT on TRANSACT VSAM)
  └─ PF3 → RETURN to COMEN01C

COTRN01C: Display single transaction
  └─ PF3 → XCTL PROGRAM('COTRN00C') (back to list)
```

**REST Flow:**
```
GET /api/v1/transactions?page=0&size=10
  → { content: [...], hasNext: true, totalPages: 5 }

GET /api/v1/transactions?page=1&size=10    (PF8 equivalent)
GET /api/v1/transactions?page=0&size=10    (PF7 equivalent)

GET /api/v1/transactions/{selectedId}      (drill-down to view)
```

### 5. Card List → Update Flow (COCRDLIC → COCRDUPC)

**CICS Flow:**
```
COCRDLIC: Browse cards via STARTBR/READNEXT on CARDDAT
  ├─ Selection → set CC-CARD-NUM, XCTL to COCRDUPC
  └─ PF3 → RETURN to COMEN01C

COCRDUPC: READ CARDDAT for UPDATE, READ CUSTDAT via CCXREF
  ├─ ENTER → validate fields, REWRITE CARDDAT
  └─ PF3 → XCTL back to COCRDLIC
```

**REST Flow:**
```
GET /api/v1/cards?page=0&size=10
  → { content: [...], hasNext: true }

GET /api/v1/cards/{selectedCardNum}       (view before edit)
PUT /api/v1/cards/{selectedCardNum}       (submit changes)
  → { embossedName, expirationDate, activeStatus }
```

### 6. Bill Payment Flow (COBIL00C)

**CICS Flow:**
```
COBIL00C: Display account balance
  ├─ First ENTER → Show balance, set CONF-PAY-FLG to prompt
  ├─ Second ENTER (confirmed) → 
  │   ├─ WRITE TRANSACT (payment record)
  │   └─ REWRITE ACCTDAT (balance = 0)
  └─ PF3 → RETURN to COMEN01C
```

**REST Flow:**
```
GET /api/v1/accounts/{id}                 (check balance)
POST /api/v1/billing/pay
  → { accountId, confirmed: true }
  ← { transactionId, previousBalance, amountPaid, newBalance: 0 }
```

---

## COMMAREA → REST State Mapping

| COMMAREA Field          | REST Equivalent                                    |
|-------------------------|----------------------------------------------------|
| CDEMO-FROM-TRANID       | HTTP Referer header / client navigation state      |
| CDEMO-FROM-PROGRAM      | Client route history                               |
| CDEMO-TO-TRANID         | Next API endpoint URL                              |
| CDEMO-TO-PROGRAM        | Next client route                                  |
| CDEMO-USER-ID           | JWT `sub` claim                                    |
| CDEMO-USER-TYPE (A/U)   | JWT `userType` claim → ROLE_ADMIN / ROLE_USER      |
| CDEMO-PGM-CONTEXT (0/1) | Not needed — REST is stateless per request         |
| CDEMO-CUST-ID           | Request parameter or path variable                 |
| CDEMO-ACCT-ID           | Path variable: `/accounts/{id}`                    |
| CDEMO-CARD-NUM          | Path variable: `/cards/{cardNum}`                  |
| CDEMO-CT00-TRN-SELECTED | Path variable: `/transactions/{id}`                |
| CDEMO-CT00-PAGE-NUM     | Query parameter: `?page=N`                         |
| CDEMO-CT00-NEXT-PAGE-FLG| Response field: `hasNext: true/false`               |

---

## VSAM File → Database Table Mapping

| VSAM File | Copybook   | Table Name             | Primary Key     |
|-----------|------------|------------------------|-----------------|
| USRSEC    | CSUSR01Y   | `users`                | `user_id`       |
| ACCTDAT   | CVACT01Y   | `accounts`             | `account_id`    |
| CARDDAT   | CVACT02Y   | `cards`                | `card_number`   |
| CUSTDAT   | CUSTREC    | `customers`            | `customer_id`   |
| TRANSACT  | CVTRA05Y   | `transactions`         | `transaction_id`|
| CCXREF    | CVACT03Y   | `card_cross_references`| `card_number`   |
| CARDAIX   | (AIX)      | Index on `cards.account_id` | —          |
| CXACAIX   | (AIX)      | Index on `card_cross_references.account_id` | — |

---

## Security Mapping

| COBOL Mechanism                    | Spring Security Equivalent               |
|------------------------------------|------------------------------------------|
| READ USRSEC, compare SEC-USR-PWD   | `AuthService.login()` + BCrypt (future)  |
| SEC-USR-TYPE = 'A'                 | `hasRole("ADMIN")`                       |
| SEC-USR-TYPE = 'U'                 | `hasRole("USER")`                        |
| COMMAREA user context              | JWT token claims (sub, userType)         |
| CICS RETURN (end session)          | Token expiry / client-side discard       |
| COADM01C admin-only menu           | `/api/v1/admin/**` → `hasRole("ADMIN")` |
| COMEN01C user-type check per option | Role-based endpoint security             |
