package com.groove33.backend.dto.response;

import com.groove33.backend.entity.ContactStatus;

import java.time.Instant;

public record ContactMessageResponse(
        Long id,
        String name,
        String email,
        String subject,
        String message,
        ContactStatus status,
        Instant createdAt,
        Instant handledAt
) {
}