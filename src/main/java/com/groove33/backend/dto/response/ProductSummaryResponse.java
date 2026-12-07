package com.groove33.backend.dto.response;

import java.math.BigDecimal;

public record ProductSummaryResponse(
        Long id,
        String sku,
        String slug,
        String title,
        String artist,
        BigDecimal price,
        BigDecimal salePrice,
        BigDecimal finalPrice,
        int discountPercent,
        Long categoryId,
        String categoryName,
        String categorySlug,
        String condition,
        String format,
        String weight,
        String rpm,
        Integer releaseYear,
        String label,
        String country,
        String coverColor,
        String coverTextColor,
        String imageUrl,
        boolean used,
        boolean featured,
        int stock,
        int criticalStock,
        Long sellerId,
        String sellerName
) {
}
