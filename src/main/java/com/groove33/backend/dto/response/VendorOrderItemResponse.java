package com.groove33.backend.dto.response;

import java.math.BigDecimal;

public record VendorOrderItemResponse(
        Long productId,
        String slug,
        String sku,
        String title,
        String artist,
        String condition,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal
) {
}
