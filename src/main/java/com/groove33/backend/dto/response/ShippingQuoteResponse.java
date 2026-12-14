package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record ShippingQuoteResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String method,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal cost,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal freeShippingThreshold,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal missingForFree,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int estimatedMinDays,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int estimatedMaxDays
) {
}
