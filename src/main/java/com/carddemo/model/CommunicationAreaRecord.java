package com.carddemo.model;

/**
 * Java 17 record mapping of COCOM01Y.cpy — CICS Communication Area.
 * Represents the session/navigation state passed between CICS programs.
 *
 * <p>COBOL structure:
 * <ul>
 *   <li>CDEMO-FROM-TRANID PIC X(04) → String</li>
 *   <li>CDEMO-FROM-PROGRAM PIC X(08) → String</li>
 *   <li>CDEMO-TO-TRANID PIC X(04) → String</li>
 *   <li>CDEMO-TO-PROGRAM PIC X(08) → String</li>
 *   <li>CDEMO-USER-ID PIC X(08) → String</li>
 *   <li>CDEMO-USER-TYPE PIC X(01) → String (A=Admin, U=User)</li>
 *   <li>CDEMO-PGM-CONTEXT PIC 9(01) → int (0=Enter, 1=Re-enter)</li>
 *   <li>CDEMO-CUST-ID PIC 9(09) → int</li>
 *   <li>CDEMO-CUST-FNAME/MNAME/LNAME PIC X(25) → String</li>
 *   <li>CDEMO-ACCT-ID PIC 9(11) → long</li>
 *   <li>CDEMO-ACCT-STATUS PIC X(01) → String</li>
 *   <li>CDEMO-CARD-NUM PIC 9(16) → long</li>
 *   <li>CDEMO-LAST-MAP/MAPSET PIC X(7) → String</li>
 * </ul>
 */
public record CommunicationAreaRecord(
        GeneralInfo generalInfo,
        CustomerInfo customerInfo,
        AccountInfo accountInfo,
        CardInfo cardInfo,
        NavigationInfo navigationInfo
) {

    public record GeneralInfo(
            String fromTransactionId,
            String fromProgram,
            String toTransactionId,
            String toProgram,
            String userId,
            String userType,
            int programContext
    ) {}

    public record CustomerInfo(
            int customerId,
            String firstName,
            String middleName,
            String lastName
    ) {}

    public record AccountInfo(
            long accountId,
            String accountStatus
    ) {}

    public record CardInfo(
            long cardNumber
    ) {}

    public record NavigationInfo(
            String lastMap,
            String lastMapset
    ) {}
}
