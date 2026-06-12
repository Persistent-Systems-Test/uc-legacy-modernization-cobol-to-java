package com.carddemo.kafka.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Account updated event DTO.
 * <p>
 * Emitted when account state changes (balance, status, limits).
 * Maps from IMS PAUTSUM0 segment (CIPAUSMY copybook) and VSAM ACCTDAT.
 * Topic uses log compaction — latest event per accountId is the current state.
 */
public class AccountUpdatedEvent {

    public enum ChangeType {
        BALANCE_UPDATE,
        STATUS_CHANGE,
        LIMIT_CHANGE,
        AUTH_COUNTER_UPDATE
    }

    private long accountId;
    private long customerId;
    private String accountStatus;
    private BigDecimal creditLimit;
    private BigDecimal cashLimit;
    private BigDecimal currentBalance;
    private BigDecimal cashBalance;
    private int approvedAuthCount;
    private int declinedAuthCount;
    private BigDecimal approvedAuthAmount;
    private BigDecimal declinedAuthAmount;
    private ChangeType changeType;
    private Instant eventTimestamp;

    public AccountUpdatedEvent() {}

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) { this.customerId = customerId; }

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }

    public BigDecimal getCashLimit() { return cashLimit; }
    public void setCashLimit(BigDecimal cashLimit) { this.cashLimit = cashLimit; }

    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }

    public BigDecimal getCashBalance() { return cashBalance; }
    public void setCashBalance(BigDecimal cashBalance) { this.cashBalance = cashBalance; }

    public int getApprovedAuthCount() { return approvedAuthCount; }
    public void setApprovedAuthCount(int approvedAuthCount) { this.approvedAuthCount = approvedAuthCount; }

    public int getDeclinedAuthCount() { return declinedAuthCount; }
    public void setDeclinedAuthCount(int declinedAuthCount) { this.declinedAuthCount = declinedAuthCount; }

    public BigDecimal getApprovedAuthAmount() { return approvedAuthAmount; }
    public void setApprovedAuthAmount(BigDecimal approvedAuthAmount) { this.approvedAuthAmount = approvedAuthAmount; }

    public BigDecimal getDeclinedAuthAmount() { return declinedAuthAmount; }
    public void setDeclinedAuthAmount(BigDecimal declinedAuthAmount) { this.declinedAuthAmount = declinedAuthAmount; }

    public ChangeType getChangeType() { return changeType; }
    public void setChangeType(ChangeType changeType) { this.changeType = changeType; }

    public Instant getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(Instant eventTimestamp) { this.eventTimestamp = eventTimestamp; }
}
