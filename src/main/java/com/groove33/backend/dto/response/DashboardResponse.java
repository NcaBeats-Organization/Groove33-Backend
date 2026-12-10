package com.groove33.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        BigDecimal revenue,
        long orders,
        BigDecimal averageOrder,
        long customers,
        long lowStock,
        int criticalStockThreshold,
        List<RevenuePoint> revenueSeries,
        List<TopProduct> topProducts,
        List<OrderResponse> recentOrders
) {
    public record RevenuePoint(String date, BigDecimal revenue, long orders) {
    }

    public record TopProduct(Long productId, String title, String artist, long quantity, BigDecimal revenue) {
    }
}
