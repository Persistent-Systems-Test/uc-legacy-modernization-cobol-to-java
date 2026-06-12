package com.carddemo.batch.model;

/**
 * Domain model representing a transaction category record.
 * Maps to TRANCATG file in CBTRN03C.cbl.
 */
public class TransactionCategory {

    private String typeCode;
    private int categoryCode;
    private String categoryDescription;

    public TransactionCategory() {
    }

    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public int getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(int categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCategoryDescription() {
        return categoryDescription;
    }

    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }
}
