package com.carddemo.model;

/**
 * Java 17 record mapping of CVTRA04Y.cpy — Transaction Type Category (VSAM RECLN 60).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>TRAN-TYPE-CD PIC X(02) → String</li>
 *   <li>TRAN-CAT-CD PIC 9(04) → int</li>
 *   <li>TRAN-CAT-TYPE-DESC PIC X(50) → String</li>
 * </ul>
 */
public record TransactionTypeCategoryRecord(
        String typeCode,
        int categoryCode,
        String description
) {}
