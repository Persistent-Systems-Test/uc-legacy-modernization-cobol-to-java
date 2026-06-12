package com.carddemo.kafka.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Authorization request DTO.
 * <p>
 * Maps from COBOL copybook CCPAURQY (PENDING-AUTH-REQUEST) fields.
 * Legacy source: MQ request queue consumed by COPAUA0C.
 *
 * @see com.carddemo.kafka.producer.AuthorizationRequestProducer
 */
public class AuthorizationRequest {

    private String authDate;
    private String authTime;
    private String cardNumber;
    private String authType;
    private String cardExpiryDate;
    private String messageType;
    private String messageSource;
    private int processingCode;
    private BigDecimal transactionAmount;
    private String merchantCategoryCode;
    private String acquirerCountryCode;
    private int posEntryMode;
    private String merchantId;
    private String merchantName;
    private String merchantCity;
    private String merchantState;
    private String merchantZip;
    private String transactionId;
    private String correlationId;
    private Instant requestTimestamp;

    public AuthorizationRequest() {}

    public String getAuthDate() { return authDate; }
    public void setAuthDate(String authDate) { this.authDate = authDate; }

    public String getAuthTime() { return authTime; }
    public void setAuthTime(String authTime) { this.authTime = authTime; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getAuthType() { return authType; }
    public void setAuthType(String authType) { this.authType = authType; }

    public String getCardExpiryDate() { return cardExpiryDate; }
    public void setCardExpiryDate(String cardExpiryDate) { this.cardExpiryDate = cardExpiryDate; }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }

    public String getMessageSource() { return messageSource; }
    public void setMessageSource(String messageSource) { this.messageSource = messageSource; }

    public int getProcessingCode() { return processingCode; }
    public void setProcessingCode(int processingCode) { this.processingCode = processingCode; }

    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(BigDecimal transactionAmount) { this.transactionAmount = transactionAmount; }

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

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public Instant getRequestTimestamp() { return requestTimestamp; }
    public void setRequestTimestamp(Instant requestTimestamp) { this.requestTimestamp = requestTimestamp; }
}
