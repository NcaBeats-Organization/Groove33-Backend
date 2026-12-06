package com.groove33.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotNull(message = "Producto requerido")
        Long productId,
        @Min(value = 1, message = "Cantidad inválida")
        int quantity
) {
}
