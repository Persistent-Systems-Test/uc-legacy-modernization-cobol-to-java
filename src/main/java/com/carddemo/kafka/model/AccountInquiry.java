package com.carddemo.kafka.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Account inquiry request/response DTO.
 * <p>
 * Replaces MQ-based CDRA transaction handled by COACCT01.cbl.
 * Legacy flow: MQ GET request -> CICS READ ACCTDAT (VSAM) -> MQ PUT reply.
 */
public class AccountInquiry {

    public enum MessageType { REQUEST, RESPONSE }

    private MessageType messageType;
    private String correlationId;
    private String functionCode;
    private long accountId;
    private String accountStatus;
    private BigDecimal currentBalance;
    private BigDecimal creditLimit;
    private String accountData;
    private String responseCode;
    private String errorMessage;
    private Instant timestamp;

    public AccountInquiry() {}

    public MessageType getMessageType() { return messageType; }
    public void setMessageType(MessageType messageType) { this.messageType = messageType; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public String getFunctionCode() { return functionCode; }
    public void setFunctionCode(String functionCode) { this.functionCode = functionCode; }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }

    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }

    public String getAccountData() { return accountData; }
    public void setAccountData(String accountData) { this.accountData = accountData; }

    public String getResponseCode() { return responseCode; }
    public void setResponseCode(String responseCode) { this.responseCode = responseCode; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
