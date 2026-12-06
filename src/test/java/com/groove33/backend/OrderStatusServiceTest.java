package com.groove33.backend;

import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.service.OrderStatusService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");
    private final OrderStatusService service = new OrderStatusService(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void persistsTrackingAndDeliveryEstimateWhenPaid() {
        Order order = Order.builder().orderNumber("G33-1042").build();
        service.initialize(order);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(order.getStatusEvents()).hasSize(1);

        boolean changed = service.transition(order, OrderStatus.PAID, "Recibimos tu pago");

        assertThat(changed).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getTrackingCode()).isEqualTo("G33-TRK-1042");
        assertThat(order.getEstimatedDeliveryAt()).isEqualTo(NOW.plusSeconds(3 * 24 * 60 * 60));
        assertThat(order.getStatusChangedAt()).isEqualTo(NOW);
        assertThat(order.getStatusEvents()).hasSize(2);
        assertThat(order.getStatusEvents().get(1).getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void rejectsTransitionOutsideAllowedFlow() {
        Order order = Order.builder().orderNumber("G33-1042").status(OrderStatus.PAID).build();

        assertThat(service.transition(order, OrderStatus.DELIVERED, "salto inválido")).isFalse();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getStatusEvents()).isEmpty();
    }
}
