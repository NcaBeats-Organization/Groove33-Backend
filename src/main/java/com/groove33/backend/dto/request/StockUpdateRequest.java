package com.groove33.backend.dto.request;

import jakarta.validation.constraints.Min;

public record StockUpdateRequest(
        @Min(value = 0, message = "Stock inválido") int stock,
        @Min(value = 0, message = "Stock crítico inválido") int criticalStock
) {
}
