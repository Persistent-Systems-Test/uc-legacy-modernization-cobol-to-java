package com.carddemo.model.dto;

import java.math.BigDecimal;
import java.util.List;

public record AccountDetailResponse(
        String accountId,
        String activeStatus,
        BigDecimal currentBalance,
        BigDecimal creditLimit,
        BigDecimal cashCreditLimit,
        String openDate,
        String expirationDate,
        String reissueDate,
        BigDecimal currentCycleCredit,
        BigDecimal currentCycleDebit,
        String addressZip,
        String groupId,
        CustomerSummary customer,
        List<CardSummary> cards
) {
}
