package com.carddemo.model;

/**
 * Java 17 record mapping of CSUSR01Y.cpy — User Security entity (VSAM RECLN 80).
 *
 * <p>COBOL PIC mapping:
 * <ul>
 *   <li>SEC-USR-ID PIC X(08) → String</li>
 *   <li>SEC-USR-FNAME PIC X(20) → String</li>
 *   <li>SEC-USR-LNAME PIC X(20) → String</li>
 *   <li>SEC-USR-PWD PIC X(08) → String</li>
 *   <li>SEC-USR-TYPE PIC X(01) → UserType (sealed)</li>
 * </ul>
 */
public record UserSecurityRecord(
        String userId,
        String firstName,
        String lastName,
        String password,
        UserType userType
) {

    public sealed interface UserType permits AdminUser, RegularUser {
        String code();
    }

    public record AdminUser() implements UserType {
        @Override
        public String code() { return "A"; }
    }

    public record RegularUser() implements UserType {
        @Override
        public String code() { return "U"; }
    }

    public static UserType parseUserType(String code) {
        return switch (code) {
            case "A" -> new AdminUser();
            case "U" -> new RegularUser();
            default -> throw new IllegalArgumentException("Unknown user type: " + code);
        };
    }
}
