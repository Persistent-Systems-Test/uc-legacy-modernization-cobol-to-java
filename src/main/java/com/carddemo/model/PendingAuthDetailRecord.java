package com.carddemo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Java 17 record mapping of IMS DBD DBPAUTP0 — PAUTDTL1 segment
 * (Pending Authorization Detail, child of PAUTSUM0, 200 bytes).
 *
 * <p>IMS field mapping:
 * <ul>
 *   <li>PAUT9CTS (char, 8 bytes, sequence key) → String (timestamp key)</li>
 *   <li>Remaining bytes contain authorization detail fields</li>
 * </ul>
 */
public record PendingAuthDetailRecord(
        long accountId,
        String authTimestampKey,
        String cardNumber,
        BigDecimal authAmount,
        String merchantId,
        String merchantName,
        String authTypeCode,
        LocalDateTime authTimestamp,
        String authStatus
) {}
