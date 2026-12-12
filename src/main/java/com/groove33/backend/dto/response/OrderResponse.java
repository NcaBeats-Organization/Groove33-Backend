package com.groove33.backend.dto.response;

import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        String customerEmail,
        String orderNumber,
        OrderStatus status,
        PaymentStatus paymentStatus,
        String trackingCode,
        Instant estimatedDeliveryAt,
        Instant statusChangedAt,
        BigDecimal subtotal,
        BigDecimal shippingCost,
        BigDecimal total,
        String shippingRecipient,
        String shippingPhone,
        String shippingAddress,
        String shippingCity,
        String shippingRegion,
        String shippingComuna,
        String notes,
        Instant createdAt,
        List<OrderItemResponse> items,
        List<OrderStatusEventResponse> statusHistory,
        String paymentRedirectUrl
) {
}
