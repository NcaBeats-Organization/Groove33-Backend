package com.groove33.backend.dto.response;

import com.groove33.backend.entity.PaymentStatus;

public record PaymentStartResponse(
        Long orderId,
        String orderNumber,
        PaymentStatus paymentStatus,
        String redirectUrl,
        boolean walletCovered
) {
}
