package com.groove33.backend.service;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DemoFulfillmentService {

    private static final List<OrderStatus> ACTIVE_STATUSES = List.of(
            OrderStatus.PAID,
            OrderStatus.PREPARING,
            OrderStatus.SHIPPED,
            OrderStatus.IN_TRANSIT
    );

    private final OrderRepository orderRepository;
    private final OrderStatusService orderStatusService;
    private final AppProperties properties;
    private final Clock clock;

    @Transactional
    public void advancePaidOrders() {
        Instant cutoff = clock.instant().minus(properties.getDemoFulfillment().getStepDelay());
        List<Order> orders = orderRepository.findByStatusInAndStatusChangedAtBefore(ACTIVE_STATUSES, cutoff);
        for (Order order : orders) {
            OrderStatus next = next(order.getStatus());
            if (next != null && orderStatusService.transition(order, next, "Avance automático demo")) {
                orderRepository.save(order);
                log.info("Pedido {} avanzó automáticamente a {}", order.getOrderNumber(), next);
            }
        }
    }

    private OrderStatus next(OrderStatus status) {
        return switch (status) {
            case PAID -> OrderStatus.PREPARING;
            case PREPARING -> OrderStatus.SHIPPED;
            case SHIPPED -> OrderStatus.IN_TRANSIT;
            case IN_TRANSIT -> OrderStatus.DELIVERED;
            default -> null;
        };
    }
}
