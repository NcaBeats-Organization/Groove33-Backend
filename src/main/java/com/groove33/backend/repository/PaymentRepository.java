package com.groove33.backend.repository;

import com.groove33.backend.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findFirstByOrderIdOrderByCreatedAtDesc(Long orderId);
    Optional<Payment> findByProviderSessionId(String providerSessionId);
    Optional<Payment> findByProviderPaymentIntentId(String providerPaymentIntentId);
    Optional<Payment> findFirstByOrderIdAndStatus(Long orderId, com.groove33.backend.entity.PaymentStatus status);
}
