package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

public record PresignUploadResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String uploadUrl,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String key,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String publicUrl,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant expiresAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Map<String, String> headers
) {
}
