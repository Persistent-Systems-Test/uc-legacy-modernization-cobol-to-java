package com.carddemo.model;

import java.time.LocalDate;

/**
 * Java 17 record mapping of CVACT02Y.cpy — Card entity (VSAM RECLN 150).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>CARD-NUM PIC X(16) → String</li>
 *   <li>CARD-ACCT-ID PIC 9(11) → long</li>
 *   <li>CARD-CVV-CD PIC 9(03) → int</li>
 *   <li>CARD-EMBOSSED-NAME PIC X(50) → String</li>
 *   <li>CARD-EXPIRAION-DATE PIC X(10) → LocalDate</li>
 *   <li>CARD-ACTIVE-STATUS PIC X(01) → String</li>
 * </ul>
 */
public record CardRecord(
        String cardNumber,
        long accountId,
        int cvvCode,
        String embossedName,
        LocalDate expirationDate,
        String activeStatus
) {}
