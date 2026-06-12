package com.carddemo.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "auth_fraud_records", indexes = {
        @Index(name = "idx_afr_account_id", columnList = "account_id"),
        @Index(name = "idx_afr_fraud", columnList = "auth_fraud"),
        @Index(name = "idx_afr_fraud_date", columnList = "fraud_report_date")
})
@IdClass(AuthFraudRecordEntity.AuthFraudRecordId.class)
public class AuthFraudRecordEntity {

    @Id
    @Column(name = "card_number", nullable = false, length = 16)
    private String cardNumber;

    @Id
    @Column(name = "auth_timestamp", nullable = false)
    private LocalDateTime authTimestamp;

    @Column(name = "auth_type", length = 4)
    private String authType;

    @Column(name = "card_expiry_date", length = 4)
    private String cardExpiryDate;

    @Column(name = "message_type", length = 6)
    private String messageType;

    @Column(name = "message_source", length = 6)
    private String messageSource;

    @Column(name = "auth_id_code", length = 6)
    private String authIdCode;

    @Column(name = "auth_response_code", length = 2)
    private String authResponseCode;

    @Column(name = "auth_response_reason", length = 4)
    private String authResponseReason;

    @Column(name = "processing_code", length = 6)
    private String processingCode;

    @Column(name = "transaction_amount", precision = 15, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "approved_amount", precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @Column(name = "merchant_category_code", length = 4)
    private String merchantCategoryCode;

    @Column(name = "acquirer_country_code", length = 3)
    private String acquirerCountryCode;

    @Column(name = "pos_entry_mode")
    private Short posEntryMode;

    @Column(name = "merchant_id", length = 15)
    private String merchantId;

    @Column(name = "merchant_name", length = 22)
    private String merchantName;

    @Column(name = "merchant_city", length = 13)
    private String merchantCity;

    @Column(name = "merchant_state", length = 2)
    private String merchantState;

    @Column(name = "merchant_zip", length = 9)
    private String merchantZip;

    @Column(name = "transaction_id", length = 15)
    private String transactionId;

    @Column(name = "match_status", length = 1)
    private String matchStatus;

    @Column(name = "auth_fraud", length = 1)
    private String authFraud;

    @Column(name = "fraud_report_date")
    private LocalDate fraudReportDate;

    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", insertable = false, updatable = false)
    private AccountEntity account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private CustomerEntity customer;

    protected AuthFraudRecordEntity() {}

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public LocalDateTime getAuthTimestamp() { return authTimestamp; }
    public void setAuthTimestamp(LocalDateTime authTimestamp) { this.authTimestamp = authTimestamp; }
    public String getAuthType() { return authType; }
    public void setAuthType(String authType) { this.authType = authType; }
    public String getCardExpiryDate() { return cardExpiryDate; }
    public void setCardExpiryDate(String cardExpiryDate) { this.cardExpiryDate = cardExpiryDate; }
    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }
    public String getMessageSource() { return messageSource; }
    public void setMessageSource(String messageSource) { this.messageSource = messageSource; }
    public String getAuthIdCode() { return authIdCode; }
    public void setAuthIdCode(String authIdCode) { this.authIdCode = authIdCode; }
    public String getAuthResponseCode() { return authResponseCode; }
    public void setAuthResponseCode(String authResponseCode) { this.authResponseCode = authResponseCode; }
    public String getAuthResponseReason() { return authResponseReason; }
    public void setAuthResponseReason(String authResponseReason) { this.authResponseReason = authResponseReason; }
    public String getProcessingCode() { return processingCode; }
    public void setProcessingCode(String processingCode) { this.processingCode = processingCode; }
    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(BigDecimal transactionAmount) { this.transactionAmount = transactionAmount; }
    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public void setApprovedAmount(BigDecimal approvedAmount) { this.approvedAmount = approvedAmount; }
    public String getMerchantCategoryCode() { return merchantCategoryCode; }
    public void setMerchantCategoryCode(String merchantCategoryCode) { this.merchantCategoryCode = merchantCategoryCode; }
    public String getAcquirerCountryCode() { return acquirerCountryCode; }
    public void setAcquirerCountryCode(String acquirerCountryCode) { this.acquirerCountryCode = acquirerCountryCode; }
    public Short getPosEntryMode() { return posEntryMode; }
    public void setPosEntryMode(Short posEntryMode) { this.posEntryMode = posEntryMode; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public String getMerchantCity() { return merchantCity; }
    public void setMerchantCity(String merchantCity) { this.merchantCity = merchantCity; }
    public String getMerchantState() { return merchantState; }
    public void setMerchantState(String merchantState) { this.merchantState = merchantState; }
    public String getMerchantZip() { return merchantZip; }
    public void setMerchantZip(String merchantZip) { this.merchantZip = merchantZip; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getMatchStatus() { return matchStatus; }
    public void setMatchStatus(String matchStatus) { this.matchStatus = matchStatus; }
    public String getAuthFraud() { return authFraud; }
    public void setAuthFraud(String authFraud) { this.authFraud = authFraud; }
    public LocalDate getFraudReportDate() { return fraudReportDate; }
    public void setFraudReportDate(LocalDate fraudReportDate) { this.fraudReportDate = fraudReportDate; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public AccountEntity getAccount() { return account; }
    public CustomerEntity getCustomer() { return customer; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public static class AuthFraudRecordId implements Serializable {
        private String cardNumber;
        private LocalDateTime authTimestamp;

        public AuthFraudRecordId() {}

        public AuthFraudRecordId(String cardNumber, LocalDateTime authTimestamp) {
            this.cardNumber = cardNumber;
            this.authTimestamp = authTimestamp;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof AuthFraudRecordId that)) return false;
            return Objects.equals(cardNumber, that.cardNumber) && Objects.equals(authTimestamp, that.authTimestamp);
        }

        @Override
        public int hashCode() {
            return Objects.hash(cardNumber, authTimestamp);
        }
    }
}
