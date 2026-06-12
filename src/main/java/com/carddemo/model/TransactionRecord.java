package com.carddemo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Java 17 record mapping of CVTRA05Y.cpy — Transaction entity (VSAM RECLN 350).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>TRAN-ID PIC X(16) → String</li>
 *   <li>TRAN-TYPE-CD PIC X(02) → String</li>
 *   <li>TRAN-CAT-CD PIC 9(04) → int</li>
 *   <li>TRAN-SOURCE PIC X(10) → String</li>
 *   <li>TRAN-DESC PIC X(100) → String</li>
 *   <li>TRAN-AMT PIC S9(09)V99 → BigDecimal</li>
 *   <li>TRAN-MERCHANT-ID PIC 9(09) → int</li>
 *   <li>TRAN-MERCHANT-NAME PIC X(50) → String</li>
 *   <li>TRAN-MERCHANT-CITY PIC X(50) → String</li>
 *   <li>TRAN-MERCHANT-ZIP PIC X(10) → String</li>
 *   <li>TRAN-CARD-NUM PIC X(16) → String</li>
 *   <li>TRAN-ORIG-TS PIC X(26) → LocalDateTime</li>
 *   <li>TRAN-PROC-TS PIC X(26) → LocalDateTime</li>
 * </ul>
 */
public record TransactionRecord(
        String transactionId,
        String typeCode,
        int categoryCode,
        String source,
        String description,
        BigDecimal amount,
        int merchantId,
        String merchantName,
        String merchantCity,
        String merchantZip,
        String cardNumber,
        LocalDateTime originTimestamp,
        LocalDateTime processedTimestamp
) {}
