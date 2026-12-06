package com.groove33.backend.dto.response;

import java.math.BigDecimal;

public record ShippingQuoteResponse(
        String method,
        BigDecimal cost,
        BigDecimal freeShippingThreshold,
        BigDecimal missingForFree,
        int estimatedMinDays,
        int estimatedMaxDays
) {
}
