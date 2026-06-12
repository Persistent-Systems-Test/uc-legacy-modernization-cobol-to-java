package com.carddemo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Java 17 record mapping of CVACT01Y.cpy — Account entity (VSAM RECLN 300).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>ACCT-ID PIC 9(11) → long</li>
 *   <li>ACCT-ACTIVE-STATUS PIC X(01) → String</li>
 *   <li>ACCT-CURR-BAL PIC S9(10)V99 → BigDecimal</li>
 *   <li>ACCT-CREDIT-LIMIT PIC S9(10)V99 → BigDecimal</li>
 *   <li>ACCT-CASH-CREDIT-LIMIT PIC S9(10)V99 → BigDecimal</li>
 *   <li>ACCT-OPEN-DATE PIC X(10) → LocalDate</li>
 *   <li>ACCT-EXPIRAION-DATE PIC X(10) → LocalDate</li>
 *   <li>ACCT-REISSUE-DATE PIC X(10) → LocalDate</li>
 *   <li>ACCT-CURR-CYC-CREDIT PIC S9(10)V99 → BigDecimal</li>
 *   <li>ACCT-CURR-CYC-DEBIT PIC S9(10)V99 → BigDecimal</li>
 *   <li>ACCT-ADDR-ZIP PIC X(10) → String</li>
 *   <li>ACCT-GROUP-ID PIC X(10) → String</li>
 * </ul>
 */
public record AccountRecord(
        long accountId,
        String activeStatus,
        BigDecimal currentBalance,
        BigDecimal creditLimit,
        BigDecimal cashCreditLimit,
        LocalDate openDate,
        LocalDate expirationDate,
        LocalDate reissueDate,
        BigDecimal currentCycleCredit,
        BigDecimal currentCycleDebit,
        String addressZip,
        String groupId
) {}
