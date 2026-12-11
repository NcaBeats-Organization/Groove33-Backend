package com.groove33.backend.dto.response;

import com.groove33.backend.entity.Role;

import java.time.Instant;
import java.time.LocalDate;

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
        LocalDate birthDate,
        Instant createdAt
) {
}
