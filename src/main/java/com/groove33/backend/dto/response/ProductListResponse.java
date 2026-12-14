package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record ProductListResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<ProductSummaryResponse> content,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int page,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int size,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long totalElements,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int totalPages,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean first,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean last
) {
}
