package com.carddemo.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Java 17 record mapping of DB2 AUTHFRDS table — Authorization Fraud Record.
 *
 * <p>DB2 column mapping:
 * <ul>
 *   <li>CARD_NUM CHAR(16) → String</li>
 *   <li>AUTH_TS TIMESTAMP → LocalDateTime</li>
 *   <li>AUTH_TYPE CHAR(4) → String</li>
 *   <li>CARD_EXPIRY_DATE CHAR(4) → String</li>
 *   <li>MESSAGE_TYPE CHAR(6) → String</li>
 *   <li>MESSAGE_SOURCE CHAR(6) → String</li>
 *   <li>AUTH_ID_CODE CHAR(6) → String</li>
 *   <li>AUTH_RESP_CODE CHAR(2) → String</li>
 *   <li>AUTH_RESP_REASON CHAR(4) → String</li>
 *   <li>PROCESSING_CODE CHAR(6) → String</li>
 *   <li>TRANSACTION_AMT DECIMAL(12,2) → BigDecimal</li>
 *   <li>APPROVED_AMT DECIMAL(12,2) → BigDecimal</li>
 *   <li>MERCHANT_CATAGORY_CODE CHAR(4) → String</li>
 *   <li>ACQR_COUNTRY_CODE CHAR(3) → String</li>
 *   <li>POS_ENTRY_MODE SMALLINT → int</li>
 *   <li>MERCHANT_ID CHAR(15) → String</li>
 *   <li>MERCHANT_NAME VARCHAR(22) → String</li>
 *   <li>MERCHANT_CITY CHAR(13) → String</li>
 *   <li>MERCHANT_STATE CHAR(02) → String</li>
 *   <li>MERCHANT_ZIP CHAR(09) → String</li>
 *   <li>TRANSACTION_ID CHAR(15) → String</li>
 *   <li>MATCH_STATUS CHAR(1) → String</li>
 *   <li>AUTH_FRAUD CHAR(1) → String</li>
 *   <li>FRAUD_RPT_DATE DATE → LocalDate</li>
 *   <li>ACCT_ID DECIMAL(11) → long</li>
 *   <li>CUST_ID DECIMAL(9) → int</li>
 * </ul>
 */
public record AuthFraudRecord(
        String cardNumber,
        LocalDateTime authTimestamp,
        String authType,
        String cardExpiryDate,
        String messageType,
        String messageSource,
        String authIdCode,
        String authResponseCode,
        String authResponseReason,
        String processingCode,
        BigDecimal transactionAmount,
        BigDecimal approvedAmount,
        String merchantCategoryCode,
        String acquirerCountryCode,
        int posEntryMode,
        String merchantId,
        String merchantName,
        String merchantCity,
        String merchantState,
        String merchantZip,
        String transactionId,
        String matchStatus,
        String authFraud,
        LocalDate fraudReportDate,
        long accountId,
        int customerId
) {}
