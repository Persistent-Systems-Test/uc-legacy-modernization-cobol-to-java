package com.carddemo.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BillPaymentResponse(
        String transactionId,
        String accountId,
        BigDecimal previousBalance,
        BigDecimal amountPaid,
        BigDecimal newBalance,
        LocalDateTime paymentTimestamp
) {
}
