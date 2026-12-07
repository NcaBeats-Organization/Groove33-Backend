package com.groove33.backend.dto.response;

import com.groove33.backend.entity.Role;

import java.time.Instant;

public record AdminUserResponse(
        Long id,
        String email,
        Role role,
        boolean active,
        String run,
        String firstName,
        String lastName,
        String companyName,
        String phone,
        String address,
        Long regionId,
        String regionName,
        Long comunaId,
        String comunaName,
        boolean profileCompleted,
        boolean newsletterOptIn,
        boolean priceAlertsOptIn,
        Instant createdAt
) {
}
