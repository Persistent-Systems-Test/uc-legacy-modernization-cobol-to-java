package com.carddemo.batch.model;

import java.time.LocalDate;

/**
 * Domain model representing a card record.
 * Maps to CARDDATA file (FD-CARDFILE-REC) in COBOL programs.
 */
public class CardRecord {

    private String cardNumber;
    private long customerId;
    private long accountId;
    private String cardStatus;
    private LocalDate expirationDate;

    public CardRecord() {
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

    public String getCardStatus() {
        return cardStatus;
    }

    public void setCardStatus(String cardStatus) {
        this.cardStatus = cardStatus;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }
}
