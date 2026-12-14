package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse<T>(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal revenue,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long orders,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal averageOrder,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long customers,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long lowStock,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) int criticalStockThreshold,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<RevenuePoint> revenueSeries,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<TopProduct> topProducts,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<T> recentOrders
) {
    public record RevenuePoint(
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String date,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal revenue,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long orders
    ) {
    }

    public record TopProduct(
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long productId,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String title,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String artist,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long quantity,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BigDecimal revenue
    ) {
    }
}
