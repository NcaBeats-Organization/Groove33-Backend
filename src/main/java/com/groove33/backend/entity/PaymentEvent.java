package com.groove33.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payment_events")
public class PaymentEvent extends AuditableEntity {

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String provider = "FINTOC";

    @Column(name = "provider_event_id", nullable = false, unique = true, length = 120)
    private String providerEventId;

    @Column(nullable = false, length = 80)
    private String type;

    @Column(columnDefinition = "text")
    private String payload;

    @Column(name = "processed_at")
    private Instant processedAt;
}
