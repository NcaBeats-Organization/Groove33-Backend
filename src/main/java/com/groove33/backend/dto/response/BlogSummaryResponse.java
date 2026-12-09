package com.groove33.backend.dto.response;

import java.time.Instant;

public record BlogSummaryResponse(
        Long id,
        String slug,
        String title,
        String excerpt,
        Instant publishedAt,
        String coverColor,
        String coverTextColor,
        String imageUrl,
        String quote
) {
}
