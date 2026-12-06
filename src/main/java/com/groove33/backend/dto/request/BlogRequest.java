package com.groove33.backend.dto.request;

import com.groove33.backend.entity.BlogStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BlogRequest(
        @NotBlank(message = "Slug requerido")
        @Size(max = 180, message = "Máximo 180 caracteres")
        String slug,
        @NotBlank(message = "Título requerido")
        @Size(max = 200, message = "Máximo 200 caracteres")
        String title,
        @NotBlank(message = "Extracto requerido")
        @Size(max = 500, message = "Máximo 500 caracteres")
        String excerpt,
        @NotBlank(message = "Categoría requerida")
        @Pattern(regexp = "Entrevistas|Reseñas|Guías|Cultura", message = "Categoría inválida")
        String category,
        BlogStatus status,
        @NotBlank(message = "Autor requerido")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String authorName,
        @Min(value = 1, message = "Tiempo inválido")
        @Max(value = 120, message = "Tiempo inválido")
        int readTime,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color inválido")
        String coverColor,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color inválido")
        String coverTextColor,
        @Size(max = 500, message = "Máximo 500 caracteres")
        String quote,
        Long relatedProductId,
        @NotEmpty(message = "Agrega al menos un párrafo")
        List<@NotBlank(message = "Párrafo vacío") String> paragraphs
) {
}
