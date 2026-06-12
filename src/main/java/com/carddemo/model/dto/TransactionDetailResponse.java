package com.carddemo.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDetailResponse(
        String transactionId,
        String typeCode,
        Integer categoryCode,
        String source,
        String description,
        BigDecimal amount,
        String merchantId,
        String merchantName,
        String merchantCity,
        String merchantZip,
        String cardNumber,
        LocalDateTime originTimestamp,
        LocalDateTime processTimestamp
) {
}
