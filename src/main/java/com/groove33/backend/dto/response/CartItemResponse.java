package com.groove33.backend.dto.response;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        Long productId,
        String slug,
        String title,
        String artist,
        String condition,
        String sellerName,
        String coverColor,
        String coverTextColor,
        String imageUrl,
        BigDecimal price,
        BigDecimal finalPrice,
        int quantity,
        int stock,
        BigDecimal subtotal
) {
}
