package com.groove33.backend.dto.response;

import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VendorOrderResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String orderNumber,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) OrderStatus status,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) PaymentStatus paymentStatus,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant createdAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant statusChangedAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal vendorSubtotal,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int vendorUnits,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<VendorOrderItemResponse> items,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<OrderStatusEventResponse> statusHistory
) {
}
