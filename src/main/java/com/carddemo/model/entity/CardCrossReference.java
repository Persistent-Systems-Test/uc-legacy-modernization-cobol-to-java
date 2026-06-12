package com.carddemo.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Maps to CCXREF VSAM record (CVACT03Y.cpy — CARD-XREF-RECORD, RECLN 50).
 *
 * <pre>
 * 01 CARD-XREF-RECORD.
 *   05 XREF-CARD-NUM   PIC X(16).
 *   05 XREF-CUST-ID    PIC 9(09).
 *   05 XREF-ACCT-ID    PIC 9(11).
 * </pre>
 */
@Entity
@Table(name = "card_cross_references")
public class CardCrossReference {

    @Id
    @Column(name = "card_number", length = 16, nullable = false)
    private String cardNumber;

    @Column(name = "customer_id", length = 9, nullable = false)
    private String customerId;

    @Column(name = "account_id", length = 11, nullable = false)
    private String accountId;

    public CardCrossReference() {
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
}
