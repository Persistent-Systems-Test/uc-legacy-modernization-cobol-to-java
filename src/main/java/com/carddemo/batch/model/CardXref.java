package com.carddemo.batch.model;

/**
 * Domain model representing a card cross-reference record.
 * Maps to CARDXREF file (FD-XREFFILE-REC) in COBOL programs.
 */
public class CardXref {

    private String cardNumber;
    private long customerId;
    private long accountId;

    public CardXref() {
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }
}
