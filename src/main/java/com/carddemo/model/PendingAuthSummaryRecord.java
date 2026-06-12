package com.carddemo.model;

import java.math.BigDecimal;

/**
 * Java 17 record mapping of IMS DBD DBPAUTP0 — PAUTSUM0 segment
 * (Pending Authorization Summary, root segment, 100 bytes).
 *
 * <p>IMS field mapping:
 * <ul>
 *   <li>ACCNTID (packed, 6 bytes) → long (account identifier)</li>
 *   <li>Remaining 94 bytes contain summary fields for pending authorizations</li>
 * </ul>
 */
public record PendingAuthSummaryRecord(
        long accountId,
        int pendingAuthCount,
        BigDecimal totalPendingAmount,
        BigDecimal oldestPendingAmount,
        String oldestPendingDate
) {}
