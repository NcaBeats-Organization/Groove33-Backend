package com.groove33.backend.dto.response;

import com.groove33.backend.entity.Role;

import java.math.BigDecimal;
import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        Role role,
        String firstName,
        String lastName,
        String name,
        String run,
        String picture,
        String authProvider,
        boolean profileCompleted,
        BigDecimal walletBalance,
        boolean newsletterOptIn,
        boolean priceAlertsOptIn,
        Instant createdAt
) {
}
