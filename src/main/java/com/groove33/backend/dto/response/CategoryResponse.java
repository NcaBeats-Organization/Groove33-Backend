package com.groove33.backend.dto.response;

public record CategoryResponse(
        Long id,
        String slug,
        String name,
        String color,
        int position,
        long productCount
) {
}
