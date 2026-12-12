package com.groove33.backend.dto.response;

import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VendorOrderResponse(
        String orderNumber,
        OrderStatus status,
        PaymentStatus paymentStatus,
        Instant createdAt,
        Instant statusChangedAt,
        BigDecimal vendorSubtotal,
        int vendorUnits,
        List<VendorOrderItemResponse> items,
        List<OrderStatusEventResponse> statusHistory
) {
}
