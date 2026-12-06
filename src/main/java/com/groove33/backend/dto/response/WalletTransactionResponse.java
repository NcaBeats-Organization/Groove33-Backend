package com.groove33.backend.dto.response;

import com.groove33.backend.entity.WalletTransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record WalletTransactionResponse(
        Long id,
        WalletTransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String description,
        Long orderId,
        Instant createdAt
) {
}
