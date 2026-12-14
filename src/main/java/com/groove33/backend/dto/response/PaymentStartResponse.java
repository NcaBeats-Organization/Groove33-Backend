package com.groove33.backend.dto.response;

import com.groove33.backend.entity.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

public record PaymentStartResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long orderId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String orderNumber,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) PaymentStatus paymentStatus,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String redirectUrl
) {
}
