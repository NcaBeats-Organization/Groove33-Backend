package com.groove33.backend.dto.response;

import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long userId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String customerEmail,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String orderNumber,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) OrderStatus status,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) PaymentStatus paymentStatus,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String trackingCode,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Instant estimatedDeliveryAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant statusChangedAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal subtotal,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal shippingCost,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal total,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String shippingRecipient,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String shippingPhone,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String shippingAddress,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String shippingCity,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String shippingRegion,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String shippingComuna,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String notes,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant createdAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<OrderItemResponse> items,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<OrderStatusEventResponse> statusHistory,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String paymentRedirectUrl
) {
}
