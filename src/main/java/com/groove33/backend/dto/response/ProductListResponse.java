package com.groove33.backend.dto.response;

import java.util.List;

public record ProductListResponse(
        List<ProductSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
