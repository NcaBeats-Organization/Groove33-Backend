package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String sku,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String slug,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String title,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String artist,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String description,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal price,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) BigDecimal salePrice,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal finalPrice,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int discountPercent,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long categoryId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String categoryName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String categorySlug,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String condition,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String format,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String weight,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String rpm,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Integer releaseYear,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String label,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String country,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String coverColor,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String coverTextColor,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String imageUrl,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean used,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean active,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int stock,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Long sellerId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String sellerName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<TrackResponse> tracks
) {
}
