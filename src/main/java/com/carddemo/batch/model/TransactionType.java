package com.carddemo.batch.model;

/**
 * Domain model representing a transaction type record.
 * Maps to TRANTYPE file in CBTRN03C.cbl.
 */
public class TransactionType {

    private String typeCode;
    private String typeDescription;

    public TransactionType() {
    }

    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public String getTypeDescription() {
        return typeDescription;
    }

    public void setTypeDescription(String typeDescription) {
        this.typeDescription = typeDescription;
    }
}
