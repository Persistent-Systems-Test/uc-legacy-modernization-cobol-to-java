package com.carddemo.model;

import java.time.LocalDate;

/**
 * Java 17 record mapping of CVCUS01Y.cpy — Customer entity (VSAM RECLN 500).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>CUST-ID PIC 9(09) → int</li>
 *   <li>CUST-FIRST-NAME PIC X(25) → String</li>
 *   <li>CUST-MIDDLE-NAME PIC X(25) → String</li>
 *   <li>CUST-LAST-NAME PIC X(25) → String</li>
 *   <li>CUST-ADDR-LINE-1/2/3 PIC X(50) → String</li>
 *   <li>CUST-ADDR-STATE-CD PIC X(02) → String</li>
 *   <li>CUST-ADDR-COUNTRY-CD PIC X(03) → String</li>
 *   <li>CUST-ADDR-ZIP PIC X(10) → String</li>
 *   <li>CUST-PHONE-NUM-1/2 PIC X(15) → String</li>
 *   <li>CUST-SSN PIC 9(09) → int</li>
 *   <li>CUST-GOVT-ISSUED-ID PIC X(20) → String</li>
 *   <li>CUST-DOB-YYYY-MM-DD PIC X(10) → LocalDate</li>
 *   <li>CUST-EFT-ACCOUNT-ID PIC X(10) → String</li>
 *   <li>CUST-PRI-CARD-HOLDER-IND PIC X(01) → String</li>
 *   <li>CUST-FICO-CREDIT-SCORE PIC 9(03) → int</li>
 * </ul>
 */
public record CustomerRecord(
        int customerId,
        String firstName,
        String middleName,
        String lastName,
        String addressLine1,
        String addressLine2,
        String addressLine3,
        String addressStateCode,
        String addressCountryCode,
        String addressZip,
        String phoneNumber1,
        String phoneNumber2,
        int ssn,
        String governmentIssuedId,
        LocalDate dateOfBirth,
        String eftAccountId,
        String primaryCardHolderIndicator,
        int ficoCreditScore
) {}
