package com.carddemo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_transactions_card_number", columnList = "card_number"),
        @Index(name = "idx_transactions_type_code", columnList = "type_code"),
        @Index(name = "idx_transactions_origin_ts", columnList = "origin_timestamp")
})
public class TransactionEntity {

    @Id
    @Column(name = "transaction_id", nullable = false, length = 16)
    private String transactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_code", nullable = false)
    private TransactionTypeEntity transactionType;

    @Column(name = "type_code", nullable = false, length = 2, insertable = false, updatable = false)
    private String typeCode;

    @Column(name = "category_code", nullable = false)
    private Short categoryCode;

    @Column(name = "source", length = 10)
    private String source;

    @Column(name = "description", length = 100)
    private String description;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "merchant_id")
    private Integer merchantId;

    @Column(name = "merchant_name", length = 50)
    private String merchantName;

    @Column(name = "merchant_city", length = 50)
    private String merchantCity;

    @Column(name = "merchant_zip", length = 10)
    private String merchantZip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_number", nullable = false)
    private CardEntity card;

    @Column(name = "card_number", nullable = false, length = 16, insertable = false, updatable = false)
    private String cardNumber;

    @Column(name = "origin_timestamp")
    private LocalDateTime originTimestamp;

    @Column(name = "processed_timestamp")
    private LocalDateTime processedTimestamp;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected TransactionEntity() {}

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public TransactionTypeEntity getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionTypeEntity transactionType) { this.transactionType = transactionType; }
    public String getTypeCode() { return typeCode; }
    public Short getCategoryCode() { return categoryCode; }
    public void setCategoryCode(Short categoryCode) { this.categoryCode = categoryCode; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Integer getMerchantId() { return merchantId; }
    public void setMerchantId(Integer merchantId) { this.merchantId = merchantId; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public String getMerchantCity() { return merchantCity; }
    public void setMerchantCity(String merchantCity) { this.merchantCity = merchantCity; }
    public String getMerchantZip() { return merchantZip; }
    public void setMerchantZip(String merchantZip) { this.merchantZip = merchantZip; }
    public CardEntity getCard() { return card; }
    public void setCard(CardEntity card) { this.card = card; }
    public String getCardNumber() { return cardNumber; }
    public LocalDateTime getOriginTimestamp() { return originTimestamp; }
    public void setOriginTimestamp(LocalDateTime originTimestamp) { this.originTimestamp = originTimestamp; }
    public LocalDateTime getProcessedTimestamp() { return processedTimestamp; }
    public void setProcessedTimestamp(LocalDateTime processedTimestamp) { this.processedTimestamp = processedTimestamp; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
