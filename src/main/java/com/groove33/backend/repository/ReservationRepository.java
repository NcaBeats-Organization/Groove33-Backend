package com.groove33.backend.repository;

import com.groove33.backend.entity.Reservation;
import com.groove33.backend.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Reservation> findByStatusAndExpiresAtBefore(ReservationStatus status, Instant now);

    @Query("""
        select coalesce(sum(r.quantity), 0) from Reservation r
        where r.product.id = :productId and r.status = com.groove33.backend.entity.ReservationStatus.PENDING and r.expiresAt > :now
        """)
    long sumActiveByProduct(@Param("productId") Long productId, @Param("now") Instant now);
}
