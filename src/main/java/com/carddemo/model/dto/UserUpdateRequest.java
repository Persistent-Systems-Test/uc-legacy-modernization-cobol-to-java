package com.carddemo.model.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @Size(max = 20) String firstName,
        @Size(max = 20) String lastName,
        @Size(max = 8) String password,
        @Pattern(regexp = "^(ADMIN|USER)$") String userType
) {
}
