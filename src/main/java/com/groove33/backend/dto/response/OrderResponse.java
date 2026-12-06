package com.groove33.backend.dto.response;

import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        OrderStatus status,
        PaymentStatus paymentStatus,
        BigDecimal subtotal,
        BigDecimal shippingCost,
        BigDecimal walletAmount,
        BigDecimal gatewayAmount,
        BigDecimal total,
        String shippingRecipient,
        String shippingPhone,
        String shippingAddress,
        String shippingCity,
        String shippingRegion,
        String shippingComuna,
        Instant createdAt,
        List<OrderItemResponse> items,
        String paymentRedirectUrl
) {
}
