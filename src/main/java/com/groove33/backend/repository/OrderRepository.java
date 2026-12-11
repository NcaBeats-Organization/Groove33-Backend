package com.groove33.backend.repository;

import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderStatus;
import com.groove33.backend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);
    List<Order> findByStatusInAndStatusChangedAtBefore(Collection<OrderStatus> statuses, Instant cutoff);

    @Query("""
        select distinct o from Order o join o.items i
        where i.sellerId = :sellerId
        order by o.createdAt desc
        """)
    Page<Order> findVendorOrders(@Param("sellerId") Long sellerId, Pageable pageable);

    @Query("""
        select coalesce(sum(o.total), 0) from Order o
        where o.status in (com.groove33.backend.entity.OrderStatus.PAID,
                           com.groove33.backend.entity.OrderStatus.PREPARING,
                           com.groove33.backend.entity.OrderStatus.SHIPPED,
                           com.groove33.backend.entity.OrderStatus.IN_TRANSIT,
                           com.groove33.backend.entity.OrderStatus.DELIVERED)
        """)
    BigDecimal sumPaidRevenue();

    @Query("""
        select coalesce(sum(o.total), 0) from Order o
        where o.status in (com.groove33.backend.entity.OrderStatus.PAID,
                           com.groove33.backend.entity.OrderStatus.PREPARING,
                           com.groove33.backend.entity.OrderStatus.SHIPPED,
                           com.groove33.backend.entity.OrderStatus.IN_TRANSIT,
                           com.groove33.backend.entity.OrderStatus.DELIVERED)
          and o.createdAt >= :from
        """)
    BigDecimal sumPaidRevenueSince(@Param("from") Instant from);

    @Query("""
        select count(o) from Order o
        where o.status in (com.groove33.backend.entity.OrderStatus.PAID,
                           com.groove33.backend.entity.OrderStatus.PREPARING,
                           com.groove33.backend.entity.OrderStatus.SHIPPED,
                           com.groove33.backend.entity.OrderStatus.IN_TRANSIT,
                           com.groove33.backend.entity.OrderStatus.DELIVERED)
          and o.createdAt >= :from
        """)
    long countPaidSince(@Param("from") Instant from);

    @Query("""
        select i.product from Order o join o.items i
        where o.status in (com.groove33.backend.entity.OrderStatus.PAID,
                           com.groove33.backend.entity.OrderStatus.PREPARING,
                           com.groove33.backend.entity.OrderStatus.SHIPPED,
                           com.groove33.backend.entity.OrderStatus.IN_TRANSIT,
                           com.groove33.backend.entity.OrderStatus.DELIVERED)
          and i.product.deletedAt is null
        group by i.product
        order by sum(i.quantity) desc, sum(i.subtotal) desc, i.product.title asc
        """)
    List<Product> findBestSellers(Pageable pageable);

    @Query("""
        select distinct o from Order o join o.items i
        where i.sellerId = :sellerId
          and o.status in (com.groove33.backend.entity.OrderStatus.PAID,
                           com.groove33.backend.entity.OrderStatus.PREPARING,
                           com.groove33.backend.entity.OrderStatus.SHIPPED,
                           com.groove33.backend.entity.OrderStatus.IN_TRANSIT,
                           com.groove33.backend.entity.OrderStatus.DELIVERED)
          and o.createdAt >= :from
        """)
    List<Order> findVendorPaidSince(@Param("sellerId") Long sellerId, @Param("from") Instant from);

    long countByStatus(OrderStatus status);

    @Query("select count(i) from Order o join o.items i where i.product.id = :productId")
    long countItemsByProductId(@Param("productId") Long productId);
}
