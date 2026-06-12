package com.carddemo.model;

/**
 * Java 17 record mapping of CVACT03Y.cpy — Card Cross-Reference (VSAM RECLN 50).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>XREF-CARD-NUM PIC X(16) → String</li>
 *   <li>XREF-CUST-ID PIC 9(09) → int</li>
 *   <li>XREF-ACCT-ID PIC 9(11) → long</li>
 * </ul>
 */
public record CardXrefRecord(
        String cardNumber,
        int customerId,
        long accountId
) {}
