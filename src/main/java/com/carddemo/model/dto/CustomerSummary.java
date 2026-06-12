package com.carddemo.model.dto;

public record CustomerSummary(
        String customerId,
        String firstName,
        String middleName,
        String lastName
) {
}
