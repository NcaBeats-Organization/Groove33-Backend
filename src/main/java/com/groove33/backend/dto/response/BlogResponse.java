package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record BlogResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String slug,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String title,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String excerpt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Instant publishedAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String coverColor,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String coverTextColor,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String imageUrl,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String content
) {
}
