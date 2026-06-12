package com.carddemo.model;

import java.math.BigDecimal;

/**
 * Java 17 record mapping of CVTRA02Y.cpy — Disclosure Group (VSAM RECLN 50).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>DIS-ACCT-GROUP-ID PIC X(10) → String</li>
 *   <li>DIS-TRAN-TYPE-CD PIC X(02) → String</li>
 *   <li>DIS-TRAN-CAT-CD PIC 9(04) → int</li>
 *   <li>DIS-INT-RATE PIC S9(04)V99 → BigDecimal</li>
 * </ul>
 */
public record DisclosureGroupRecord(
        String accountGroupId,
        String transactionTypeCode,
        int transactionCategoryCode,
        BigDecimal interestRate
) {}
