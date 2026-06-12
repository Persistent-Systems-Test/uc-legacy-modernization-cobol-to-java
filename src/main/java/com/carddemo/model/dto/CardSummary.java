package com.carddemo.model.dto;

public record CardSummary(
        String cardNumber,
        String accountId,
        String embossedName,
        String expirationDate,
        String activeStatus
) {
}
