package com.carddemo.model.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CardUpdateRequest(
        @Size(max = 50) String embossedName,
        String expirationDate,
        @Pattern(regexp = "^[YN]$") String activeStatus
) {
}
