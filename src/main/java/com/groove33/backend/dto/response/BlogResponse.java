package com.groove33.backend.dto.response;

import com.groove33.backend.entity.BlogStatus;

import java.time.Instant;
import java.util.List;

public record BlogResponse(
        Long id,
        String slug,
        String title,
        String excerpt,
        String category,
        BlogStatus status,
        String author,
        Instant publishedAt,
        int readTime,
        String coverColor,
        String coverTextColor,
        String quote,
        Long relatedProductId,
        String relatedProductSlug,
        List<String> content
) {
}
