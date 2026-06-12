package com.carddemo.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AccountUpdateRequest(
        @Pattern(regexp = "^[YN]$") String activeStatus,
        @DecimalMin("0") BigDecimal creditLimit,
        @DecimalMin("0") BigDecimal cashCreditLimit,
        String expirationDate,
        String reissueDate,
        @Size(max = 10) String groupId
) {
}
