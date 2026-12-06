package com.groove33.backend.dto.response;

import com.groove33.backend.entity.BlogStatus;

import java.time.Instant;
import java.util.List;

public record BlogResponse(
        Long id,
        String slug,
        String title,
        String excerpt,
        BlogStatus status,
        String author,
        Instant publishedAt,
        int readTime,
        String coverColor,
        String coverTextColor,
        String imageUrl,
        String quote,
        List<String> content
) {
}
