package com.groove33.backend.dto.response;

public record SessionResponse(
        boolean authenticated,
        boolean canRefresh,
        UserResponse user
) {
}
