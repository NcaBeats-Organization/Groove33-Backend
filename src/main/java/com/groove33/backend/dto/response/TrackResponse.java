package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record TrackResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String side,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int position,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String title,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String duration
) {
}
