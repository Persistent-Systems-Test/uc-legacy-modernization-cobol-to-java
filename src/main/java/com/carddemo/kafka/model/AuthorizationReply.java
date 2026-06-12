package com.carddemo.kafka.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Authorization reply DTO.
 * <p>
 * Maps from COBOL copybook CCPAURLY (PENDING-AUTH-RESPONSE) fields.
 * Legacy source: MQ reply queue written by COPAUA0C.
 * <p>
 * Response codes (from COPAUS1C WS-DECLINE-REASON-TABLE):
 * <ul>
 *   <li>0000 - APPROVED</li>
 *   <li>3100 - INVALID CARD</li>
 *   <li>4100 - INSUFFICIENT FUND</li>
 *   <li>4200 - CARD NOT ACTIVE</li>
 *   <li>4300 - ACCOUNT CLOSED</li>
 *   <li>4400 - EXCEEDED DAILY LIMIT</li>
 *   <li>5100 - CARD FRAUD</li>
 *   <li>5200 - MERCHANT FRAUD</li>
 *   <li>5300 - LOST CARD</li>
 *   <li>9000 - UNKNOWN</li>
 * </ul>
 */
public class AuthorizationReply {

    private String cardNumber;
    private String transactionId;
    private String authIdCode;
    private String authResponseCode;
    private String authResponseReason;
    private BigDecimal approvedAmount;
    private String correlationId;
    private Instant replyTimestamp;

    public AuthorizationReply() {}

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getAuthIdCode() { return authIdCode; }
    public void setAuthIdCode(String authIdCode) { this.authIdCode = authIdCode; }

    public String getAuthResponseCode() { return authResponseCode; }
    public void setAuthResponseCode(String authResponseCode) { this.authResponseCode = authResponseCode; }

    public String getAuthResponseReason() { return authResponseReason; }
    public void setAuthResponseReason(String authResponseReason) { this.authResponseReason = authResponseReason; }

    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public void setApprovedAmount(BigDecimal approvedAmount) { this.approvedAmount = approvedAmount; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public Instant getReplyTimestamp() { return replyTimestamp; }
    public void setReplyTimestamp(Instant replyTimestamp) { this.replyTimestamp = replyTimestamp; }
}
