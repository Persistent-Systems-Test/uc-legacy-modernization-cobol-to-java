package com.carddemo.model;

/**
 * Java 17 record mapping of CVTRA03Y.cpy — Transaction Type (VSAM RECLN 60).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>TRAN-TYPE PIC X(02) → String</li>
 *   <li>TRAN-TYPE-DESC PIC X(50) → String</li>
 * </ul>
 */
public record TransactionTypeRecord(
        String typeCode,
        String description
) {}
