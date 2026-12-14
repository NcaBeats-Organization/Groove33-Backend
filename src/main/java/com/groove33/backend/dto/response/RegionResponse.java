package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record RegionResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String code
) {
}
