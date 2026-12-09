package com.groove33.backend.dto.response;

import java.time.Instant;
import java.util.List;

public record BlogResponse(
        Long id,
        String slug,
        String title,
        String excerpt,
        Instant publishedAt,
        String coverColor,
        String coverTextColor,
        String imageUrl,
        String quote,
        List<String> content
) {
}
