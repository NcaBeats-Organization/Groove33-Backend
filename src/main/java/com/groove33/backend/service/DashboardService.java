package com.groove33.backend.service;

import com.groove33.backend.common.InventoryRules;
import com.groove33.backend.dto.response.DashboardResponse;
import com.groove33.backend.dto.response.OrderResponse;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderItem;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.Role;
import com.groove33.backend.mapper.OrderMapper;
import com.groove33.backend.repository.OrderRepository;
import com.groove33.backend.repository.ProductRepository;
import com.groove33.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    @Transactional(readOnly = true)
    public DashboardResponse admin(int days) {
        List<Order> all = orderRepository.findAll();
        List<Order> paid = all.stream().filter(o -> isPaid(o.getStatus())).toList();
        long customers = userRepository.countByRole(Role.CLIENTE);
        List<Product> products = productRepository.findAll().stream().filter(Product::isActive).toList();
        long lowStock = products.stream()
                .filter(p -> p.getStock() <= InventoryRules.CRITICAL_STOCK_THRESHOLD)
                .count();
        return build(paid, all, customers, lowStock, days, null, false);
    }

    @Transactional(readOnly = true)
    public DashboardResponse vendor(Long sellerId, int days) {
        Instant from = LocalDate.now().minusDays(Math.max(1, days)).atStartOfDay().toInstant(ZoneOffset.UTC);
        List<Order> vendorPaid = orderRepository.findVendorPaidSince(sellerId, from);
        List<Order> recent = orderRepository.findVendorOrders(sellerId, PageRequest.of(0, 5)).getContent();
        long customers = vendorPaid.stream().map(o -> o.getUser().getId()).distinct().count();
        List<Product> products = productRepository.findBySellerIdAndDeletedAtIsNullOrderByCreatedAtDesc(sellerId);
        long lowStock = products.stream()
                .filter(p -> p.getStock() <= InventoryRules.CRITICAL_STOCK_THRESHOLD)
                .count();
        return build(vendorPaid, recent, customers, lowStock, days, sellerId, true);
    }

    private DashboardResponse build(List<Order> paid, List<Order> recentSource, long customers,
                                    long lowStock, int days, Long sellerId, boolean vendor) {
        BigDecimal revenue = paid.stream().map(Order::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        long orderCount = paid.size();
        BigDecimal average = orderCount == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(orderCount), 2, java.math.RoundingMode.HALF_UP);

        LocalDate start = LocalDate.now().minusDays(Math.max(1, days) - 1L);
        Map<LocalDate, List<Order>> byDate = new LinkedHashMap<>();
        for (int i = 0; i < Math.max(1, days); i++) byDate.put(start.plusDays(i), new ArrayList<>());
        for (Order order : paid) {
            LocalDate date = order.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate();
            if (byDate.containsKey(date)) byDate.get(date).add(order);
        }
        List<DashboardResponse.RevenuePoint> series = byDate.entrySet().stream()
                .map(entry -> new DashboardResponse.RevenuePoint(
                        entry.getKey().toString(),
                        entry.getValue().stream().map(Order::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add),
                        entry.getValue().size()))
                .toList();

        Map<Long, TopAccumulator> top = new LinkedHashMap<>();
        for (Order order : paid) {
            for (OrderItem item : order.getItems()) {
                if (vendor && (item.getProduct().getSeller() == null
                        || !item.getProduct().getSeller().getId().equals(sellerId))) continue;
                top.computeIfAbsent(item.getProduct().getId(), id -> new TopAccumulator(
                                id, item.getTitle(), item.getArtist()))
                        .add(item.getQuantity(), item.getSubtotal());
            }
        }
        List<DashboardResponse.TopProduct> topProducts = top.values().stream()
                .sorted(Comparator.comparing(TopAccumulator::revenue).reversed())
                .limit(6)
                .map(t -> new DashboardResponse.TopProduct(t.productId, t.title, t.artist, t.quantity, t.revenue))
                .toList();

        List<OrderResponse> recent = recentSource.stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .limit(5)
                .map(order -> orderMapper.toResponse(order, null))
                .toList();

        return new DashboardResponse(
                revenue,
                orderCount,
                average,
                customers,
                lowStock,
                InventoryRules.CRITICAL_STOCK_THRESHOLD,
                series,
                topProducts,
                recent);
    }

    private boolean isPaid(OrderStatus status) {
        return status == OrderStatus.PAID
                || status == OrderStatus.PREPARING
                || status == OrderStatus.SHIPPED
                || status == OrderStatus.IN_TRANSIT
                || status == OrderStatus.DELIVERED;
    }

    private static class TopAccumulator {
        private final Long productId;
        private final String title;
        private final String artist;
        private long quantity;
        private BigDecimal revenue = BigDecimal.ZERO;

        private TopAccumulator(Long productId, String title, String artist) {
            this.productId = productId;
            this.title = title;
            this.artist = artist;
        }

        private void add(long qty, BigDecimal amount) {
            quantity += qty;
            revenue = revenue.add(amount);
        }

        private BigDecimal revenue() {
            return revenue;
        }
    }
}
