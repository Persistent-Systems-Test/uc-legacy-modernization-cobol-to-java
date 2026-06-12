package com.carddemo.kafka.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Fraud event DTO.
 * <p>
 * Maps all 27 columns of DB2 CARDDEMO.AUTHFRDS table.
 * Legacy source: COPAUS2C EXEC SQL INSERT.
 */
public class FraudEvent {

    private String cardNumber;
    private String authTimestamp;
    private String authType;
    private String cardExpiryDate;
    private String messageType;
    private String messageSource;
    private String authIdCode;
    private String authResponseCode;
    private String authResponseReason;
    private int processingCode;
    private BigDecimal transactionAmount;
    private BigDecimal approvedAmount;
    private String merchantCategoryCode;
    private String acquirerCountryCode;
    private int posEntryMode;
    private String merchantId;
    private String merchantName;
    private String merchantCity;
    private String merchantState;
    private String merchantZip;
    private String transactionId;
    private String matchStatus;
    private String authFraud;
    private String fraudReportDate;
    private long accountId;
    private long customerId;
    private Instant eventTimestamp;

    public FraudEvent() {}

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getAuthTimestamp() { return authTimestamp; }
    public void setAuthTimestamp(String authTimestamp) { this.authTimestamp = authTimestamp; }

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

    public int getProcessingCode() { return processingCode; }
    public void setProcessingCode(int processingCode) { this.processingCode = processingCode; }

    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(BigDecimal transactionAmount) { this.transactionAmount = transactionAmount; }

    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public void setApprovedAmount(BigDecimal approvedAmount) { this.approvedAmount = approvedAmount; }

    public String getMerchantCategoryCode() { return merchantCategoryCode; }
    public void setMerchantCategoryCode(String merchantCategoryCode) { this.merchantCategoryCode = merchantCategoryCode; }

    public String getAcquirerCountryCode() { return acquirerCountryCode; }
    public void setAcquirerCountryCode(String acquirerCountryCode) { this.acquirerCountryCode = acquirerCountryCode; }

    public int getPosEntryMode() { return posEntryMode; }
    public void setPosEntryMode(int posEntryMode) { this.posEntryMode = posEntryMode; }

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

    public String getFraudReportDate() { return fraudReportDate; }
    public void setFraudReportDate(String fraudReportDate) { this.fraudReportDate = fraudReportDate; }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) { this.customerId = customerId; }

    public Instant getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }
}
