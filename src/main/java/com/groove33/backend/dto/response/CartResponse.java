package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<CartItemResponse> items,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int totalItems,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal subtotal
) {
}
