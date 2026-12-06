package com.groove33.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CartSlugRequest(
        @NotBlank(message = "Producto requerido") String slug,
        @Min(value = 1, message = "Cantidad inválida") int quantity
) {
}
