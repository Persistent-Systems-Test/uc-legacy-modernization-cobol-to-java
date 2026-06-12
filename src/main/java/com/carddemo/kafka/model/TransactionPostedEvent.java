package com.carddemo.kafka.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Transaction posted event DTO.
 * <p>
 * Emitted when a transaction is posted to an account, replacing batch
 * processing cycles from CBTRN01C/CBTRN02C/CBTRN03C and online transaction
 * processing from COTRN00C/COTRN01C/COTRN02C.
 */
public class TransactionPostedEvent {

    private String transactionId;
    private long accountId;
    private String cardNumber;
    private String transactionTypeCode;
    private String transactionTypeDescription;
    private String transactionCategoryCode;
    private BigDecimal transactionAmount;
    private String merchantId;
    private String merchantName;
    private String transactionDate;
    private String transactionTime;
    private Instant postingTimestamp;

    public TransactionPostedEvent() {}

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getTransactionTypeCode() { return transactionTypeCode; }
    public void setTransactionTypeCode(String transactionTypeCode) { this.transactionTypeCode = transactionTypeCode; }

    public String getTransactionTypeDescription() { return transactionTypeDescription; }
    public void setTransactionTypeDescription(String transactionTypeDescription) { this.transactionTypeDescription = transactionTypeDescription; }

    public String getTransactionCategoryCode() { return transactionCategoryCode; }
    public void setTransactionCategoryCode(String transactionCategoryCode) { this.transactionCategoryCode = transactionCategoryCode; }

    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(BigDecimal transactionAmount) { this.transactionAmount = transactionAmount; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }

    public String getTransactionDate() { return transactionDate; }
    public void setTransactionDate(String transactionDate) { this.transactionDate = transactionDate; }

    public String getTransactionTime() { return transactionTime; }
    public void setTransactionTime(String transactionTime) { this.transactionTime = transactionTime; }

    public Instant getPostingTimestamp() { return postingTimestamp; }
    public void setPostingTimestamp(Instant postingTimestamp) { this.postingTimestamp = postingTimestamp; }
}
