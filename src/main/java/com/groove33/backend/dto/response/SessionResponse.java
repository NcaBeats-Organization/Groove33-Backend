package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record SessionResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean authenticated,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean canRefresh,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) UserResponse user
) {
}
