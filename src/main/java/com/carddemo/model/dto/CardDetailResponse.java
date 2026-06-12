package com.carddemo.model.dto;

public record CardDetailResponse(
        String cardNumber,
        String accountId,
        Integer cvvCode,
        String embossedName,
        String expirationDate,
        String activeStatus,
        CustomerSummary customer
) {
}
