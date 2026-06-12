package com.carddemo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pending_auth_details", indexes = {
        @Index(name = "idx_pad_account_id", columnList = "account_id"),
        @Index(name = "idx_pad_card_number", columnList = "card_number"),
        @Index(name = "idx_pad_auth_timestamp", columnList = "auth_timestamp")
})
public class PendingAuthDetailEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "auth_timestamp_key", nullable = false, length = 8)
    private String authTimestampKey;

    @Column(name = "card_number", nullable = false, length = 16)
    private String cardNumber;

    @Column(name = "auth_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal authAmount;

    @Column(name = "merchant_id", length = 15)
    private String merchantId;

    @Column(name = "merchant_name", length = 50)
    private String merchantName;

    @Column(name = "auth_type_code", length = 4)
    private String authTypeCode;

    @Column(name = "auth_timestamp", nullable = false)
    private LocalDateTime authTimestamp;

    @Column(name = "auth_status", nullable = false, length = 1)
    private String authStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", insertable = false, updatable = false)
    private PendingAuthSummaryEntity pendingAuthSummary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_number", insertable = false, updatable = false)
    private CardEntity card;

    protected PendingAuthDetailEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public String getAuthTimestampKey() { return authTimestampKey; }
    public void setAuthTimestampKey(String authTimestampKey) { this.authTimestampKey = authTimestampKey; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public BigDecimal getAuthAmount() { return authAmount; }
    public void setAuthAmount(BigDecimal authAmount) { this.authAmount = authAmount; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public String getAuthTypeCode() { return authTypeCode; }
    public void setAuthTypeCode(String authTypeCode) { this.authTypeCode = authTypeCode; }
    public LocalDateTime getAuthTimestamp() { return authTimestamp; }
    public void setAuthTimestamp(LocalDateTime authTimestamp) { this.authTimestamp = authTimestamp; }
    public String getAuthStatus() { return authStatus; }
    public void setAuthStatus(String authStatus) { this.authStatus = authStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public PendingAuthSummaryEntity getPendingAuthSummary() { return pendingAuthSummary; }
    public CardEntity getCard() { return card; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
