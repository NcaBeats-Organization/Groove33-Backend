package com.groove33.backend.dto.response;

import com.groove33.backend.entity.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record OrderStatusEventResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) OrderStatus status,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String note,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant occurredAt
) {
}
