package com.carddemo.batch.model;

import java.math.BigDecimal;

/**
 * Domain model representing a disclosure group record.
 * Maps to DISCGRP file (FD-DISCGRP-REC) in CBACT04C.cbl.
 * Used for interest rate lookups during interest calculation.
 */
public class DisclosureGroup {

    private String accountGroupId;
    private String transactionTypeCode;
    private int transactionCategoryCode;
    private BigDecimal interestRate;
    private BigDecimal minimumCharge;

    public DisclosureGroup() {
    }

    public String getAccountGroupId() {
        return accountGroupId;
    }

    public void setAccountGroupId(String accountGroupId) {
        this.accountGroupId = accountGroupId;
    }

    public String getTransactionTypeCode() {
        return transactionTypeCode;
    }

    public void setTransactionTypeCode(String transactionTypeCode) {
        this.transactionTypeCode = transactionTypeCode;
    }

    public int getTransactionCategoryCode() {
        return transactionCategoryCode;
    }

    public void setTransactionCategoryCode(int transactionCategoryCode) {
        this.transactionCategoryCode = transactionCategoryCode;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public BigDecimal getMinimumCharge() {
        return minimumCharge;
    }

    public void setMinimumCharge(BigDecimal minimumCharge) {
        this.minimumCharge = minimumCharge;
    }
}
