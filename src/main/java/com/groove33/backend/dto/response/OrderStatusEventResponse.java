package com.groove33.backend.dto.response;

import com.groove33.backend.entity.OrderStatus;

import java.time.Instant;

public record OrderStatusEventResponse(
        OrderStatus status,
        String note,
        Instant occurredAt
) {
}
