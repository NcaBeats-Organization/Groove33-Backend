package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record CartItemResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long productId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String slug,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String title,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String artist,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String condition,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String sellerName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String coverColor,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String coverTextColor,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String imageUrl,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal price,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal finalPrice,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int quantity,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int stock,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal subtotal
) {
}
