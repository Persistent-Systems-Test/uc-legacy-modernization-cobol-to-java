package com.carddemo.model;

import java.time.LocalDateTime;

/**
 * Java 17 record mapping of CVEXPORT.cpy — Multi-Record Export Layout (RECLN 500).
 * Uses a sealed interface to represent the REDEFINES structure where the record
 * data section is reinterpreted based on the record type.
 *
 * <p>COBOL structure:
 * <ul>
 *   <li>EXPORT-REC-TYPE PIC X(1) — discriminator for REDEFINES</li>
 *   <li>EXPORT-TIMESTAMP PIC X(26)</li>
 *   <li>EXPORT-SEQUENCE-NUM PIC 9(9) COMP</li>
 *   <li>EXPORT-BRANCH-ID PIC X(4)</li>
 *   <li>EXPORT-REGION-CODE PIC X(5)</li>
 *   <li>EXPORT-RECORD-DATA PIC X(460) — REDEFINES for Customer/Account/Transaction/Card/Xref</li>
 * </ul>
 */
public record ExportRecord(
        String recordType,
        LocalDateTime timestamp,
        int sequenceNumber,
        String branchId,
        String regionCode,
        ExportData data
) {

    public sealed interface ExportData
            permits CustomerExportData, AccountExportData, TransactionExportData,
                    CardXrefExportData, CardExportData {}

    public record CustomerExportData(CustomerRecord customer) implements ExportData {}
    public record AccountExportData(AccountRecord account) implements ExportData {}
    public record TransactionExportData(TransactionRecord transaction) implements ExportData {}
    public record CardXrefExportData(CardXrefRecord xref) implements ExportData {}
    public record CardExportData(CardRecord card) implements ExportData {}
}
