package com.groove33.backend.repository;

import com.groove33.backend.entity.PaymentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentEventRepository extends JpaRepository<PaymentEvent, Long> {
    boolean existsByProviderEventId(String providerEventId);
}
