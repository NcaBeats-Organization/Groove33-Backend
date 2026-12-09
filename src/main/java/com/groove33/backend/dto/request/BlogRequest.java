package com.groove33.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BlogRequest(
        @NotBlank(message = "Título requerido")
        @Size(max = 200, message = "Máximo 200 caracteres")
        String title,
        @NotBlank(message = "Descripción requerida")
        @Size(max = 500, message = "Máximo 500 caracteres")
        String excerpt,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color inválido")
        String coverColor,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color inválido")
        String coverTextColor,
        @NotBlank(message = "Imagen requerida")
        @Size(max = 500, message = "Máximo 500 caracteres")
        String imageUrl,
        @NotBlank(message = "Agrega contenido")
        String content
) {
}
