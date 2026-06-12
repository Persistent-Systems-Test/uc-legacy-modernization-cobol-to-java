package com.carddemo.model;

import java.math.BigDecimal;

/**
 * Java 17 record mapping of CVTRA01Y.cpy — Transaction Category Balance (VSAM RECLN 50).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>TRANCAT-ACCT-ID PIC 9(11) → long</li>
 *   <li>TRANCAT-TYPE-CD PIC X(02) → String</li>
 *   <li>TRANCAT-CD PIC 9(04) → int</li>
 *   <li>TRAN-CAT-BAL PIC S9(09)V99 → BigDecimal</li>
 * </ul>
 */
public record TransactionCategoryBalanceRecord(
        long accountId,
        String typeCode,
        int categoryCode,
        BigDecimal balance
) {}
