package com.carddemo.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record BillPaymentRequest(
        @NotBlank @Pattern(regexp = "^\\d{11}$") String accountId,
        @NotNull Boolean confirmed
) {
}
