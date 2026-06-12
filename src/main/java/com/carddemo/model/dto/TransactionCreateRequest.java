package com.carddemo.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record TransactionCreateRequest(
        @NotBlank @Size(max = 2) String typeCode,
        @NotNull Integer categoryCode,
        @Size(max = 10) String source,
        @Size(max = 100) String description,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        String merchantId,
        @Size(max = 50) String merchantName,
        @Size(max = 50) String merchantCity,
        @Size(max = 10) String merchantZip,
        @NotBlank @Pattern(regexp = "^\\d{16}$") String cardNumber,
        String transactionDate
) {
}
