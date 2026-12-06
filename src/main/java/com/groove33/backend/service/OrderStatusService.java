package com.groove33.backend.service;

import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderStatusService {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.ofEntries(
            Map.entry(OrderStatus.PENDING_PAYMENT,
                    EnumSet.of(OrderStatus.PAID, OrderStatus.PAYMENT_FAILED, OrderStatus.CANCELLED)),
            Map.entry(OrderStatus.PAID,
                    EnumSet.of(OrderStatus.PREPARING, OrderStatus.CANCELLED, OrderStatus.REFUNDED)),
            Map.entry(OrderStatus.PREPARING,
                    EnumSet.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED, OrderStatus.REFUNDED)),
            Map.entry(OrderStatus.SHIPPED,
                    EnumSet.of(OrderStatus.IN_TRANSIT, OrderStatus.CANCELLED, OrderStatus.REFUNDED)),
            Map.entry(OrderStatus.IN_TRANSIT,
                    EnumSet.of(OrderStatus.DELIVERED)),
            Map.entry(OrderStatus.DELIVERED,
                    EnumSet.of(OrderStatus.REFUNDED)),
            Map.entry(OrderStatus.PAYMENT_FAILED,
                    EnumSet.of(OrderStatus.PAID, OrderStatus.CANCELLED)),
            Map.entry(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class)),
            Map.entry(OrderStatus.REFUNDED, EnumSet.noneOf(OrderStatus.class))
    );

    private final Clock clock;

    public void initialize(Order order) {
        Instant now = clock.instant();
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setStatusChangedAt(now);
        order.addStatusEvent(event(OrderStatus.PENDING_PAYMENT, "Pedido creado", now));
    }

    public boolean transition(Order order, OrderStatus next, String note) {
        if (next == null || order.getStatus() == next) return false;
        Set<OrderStatus> allowed = ALLOWED.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(next)) return false;

        Instant now = clock.instant();
        order.setStatus(next);
        order.setStatusChangedAt(now);
        if (next == OrderStatus.PAID) {
            if (order.getTrackingCode() == null || order.getTrackingCode().isBlank()) {
                order.setTrackingCode(trackingCode(order));
            }
            if (order.getEstimatedDeliveryAt() == null) {
                order.setEstimatedDeliveryAt(now.plus(3, ChronoUnit.DAYS));
            }
        }
        order.addStatusEvent(event(next, note, now));
        return true;
    }

    private OrderStatusEvent event(OrderStatus status, String note, Instant occurredAt) {
        return OrderStatusEvent.builder()
                .status(status)
                .note(note)
                .occurredAt(occurredAt)
                .build();
    }

    private String trackingCode(Order order) {
        String suffix = order.getOrderNumber() == null
                ? String.valueOf(order.getId())
                : order.getOrderNumber().replaceFirst("^G33-", "");
        return "G33-TRK-" + suffix;
    }
}
