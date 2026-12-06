package com.groove33.backend;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.service.DemoFulfillmentService;
import com.groove33.backend.service.OrderStatusService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DemoFulfillmentServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");

    @Test
    void advancesPaidOrderAfterStepDelay() {
        OrderRepository repository = mock(OrderRepository.class);
        OrderStatusService statusService = mock(OrderStatusService.class);
        AppProperties properties = new AppProperties();
        properties.getDemoFulfillment().setStepDelay(Duration.ofSeconds(30));
        Order order = Order.builder().orderNumber("G33-1042").status(OrderStatus.PAID).build();
        when(repository.findByStatusInAndStatusChangedAtBefore(any(), any())).thenReturn(List.of(order));
        when(statusService.transition(eq(order), eq(OrderStatus.PREPARING), anyString())).thenReturn(true);

        DemoFulfillmentService service = new DemoFulfillmentService(
                repository, statusService, properties, Clock.fixed(NOW, ZoneOffset.UTC));
        service.advancePaidOrders();

        verify(statusService).transition(order, OrderStatus.PREPARING, "Avance automático demo");
        verify(repository).save(order);
    }

    @Test
    void checksOrdersAgainstStepDelay() {
        OrderRepository repository = mock(OrderRepository.class);
        OrderStatusService statusService = mock(OrderStatusService.class);
        AppProperties properties = new AppProperties();
        properties.getDemoFulfillment().setStepDelay(Duration.ofSeconds(30));
        when(repository.findByStatusInAndStatusChangedAtBefore(any(), any())).thenReturn(List.of());

        DemoFulfillmentService service = new DemoFulfillmentService(
                repository, statusService, properties, Clock.fixed(NOW, ZoneOffset.UTC));
        service.advancePaidOrders();

        var cutoffCaptor = org.mockito.ArgumentCaptor.forClass(Instant.class);
        verify(repository).findByStatusInAndStatusChangedAtBefore(any(), cutoffCaptor.capture());
        assertThat(cutoffCaptor.getValue()).isEqualTo(NOW.minusSeconds(30));
    }
}
