package com.carddemo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Java 17 record mapping of CVTRA06Y.cpy — Daily Transaction (VSAM RECLN 350).
 * Identical structure to TransactionRecord but used for daily batch processing.
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>DALYTRAN-ID PIC X(16) → String</li>
 *   <li>DALYTRAN-TYPE-CD PIC X(02) → String</li>
 *   <li>DALYTRAN-CAT-CD PIC 9(04) → int</li>
 *   <li>DALYTRAN-SOURCE PIC X(10) → String</li>
 *   <li>DALYTRAN-DESC PIC X(100) → String</li>
 *   <li>DALYTRAN-AMT PIC S9(09)V99 → BigDecimal</li>
 *   <li>DALYTRAN-MERCHANT-ID PIC 9(09) → int</li>
 *   <li>DALYTRAN-MERCHANT-NAME PIC X(50) → String</li>
 *   <li>DALYTRAN-MERCHANT-CITY PIC X(50) → String</li>
 *   <li>DALYTRAN-MERCHANT-ZIP PIC X(10) → String</li>
 *   <li>DALYTRAN-CARD-NUM PIC X(16) → String</li>
 *   <li>DALYTRAN-ORIG-TS PIC X(26) → LocalDateTime</li>
 *   <li>DALYTRAN-PROC-TS PIC X(26) → LocalDateTime</li>
 * </ul>
 */
public record DailyTransactionRecord(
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
