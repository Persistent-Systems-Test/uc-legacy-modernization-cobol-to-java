package com.carddemo.batch.model;

import java.math.BigDecimal;

/**
 * Domain model representing a transaction category balance record.
 * Maps to TCATBALF file (FD-TRAN-CAT-BAL-RECORD) in COBOL programs.
 * Key: accountId + typeCode + categoryCode
 */
public class TransactionCategoryBalance {

    private long accountId;
    private String transactionTypeCode;
    private int transactionCategoryCode;
    private BigDecimal balance;

    public TransactionCategoryBalance() {
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
