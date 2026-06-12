package com.carddemo.batch.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain model representing a pending authorization record.
 * Maps to the IMS DLI pending auth segments in CBPAUP0C.cbl.
 */
public class PendingAuthorization {

    private String authorizationId;
    private String cardNumber;
    private long accountId;
    private BigDecimal amount;
    private LocalDateTime authorizationTimestamp;
    private LocalDateTime expirationTimestamp;
    private String merchantId;
    private String status;

    public PendingAuthorization() {
    }

    public String getAuthorizationId() {
        return authorizationId;
    }

    public void setAuthorizationId(String authorizationId) {
        this.authorizationId = authorizationId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getAuthorizationTimestamp() {
        return authorizationTimestamp;
    }

    public void setAuthorizationTimestamp(LocalDateTime authorizationTimestamp) {
        this.authorizationTimestamp = authorizationTimestamp;
    }

    public LocalDateTime getExpirationTimestamp() {
        return expirationTimestamp;
    }

    public void setExpirationTimestamp(LocalDateTime expirationTimestamp) {
        this.expirationTimestamp = expirationTimestamp;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
