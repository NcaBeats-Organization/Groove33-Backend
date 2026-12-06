package com.groove33.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        @NotBlank(message = "Código requerido")
        @Size(min = 3, message = "Mínimo 3 caracteres")
        String sku,
        @NotBlank(message = "Slug requerido")
        @Size(max = 160, message = "Máximo 160 caracteres")
        String slug,
        @NotBlank(message = "Nombre requerido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String title,
        @NotBlank(message = "Artista requerido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String artist,
        @Size(max = 500, message = "Máximo 500 caracteres")
        String description,
        @NotNull(message = "Precio requerido")
        @DecimalMin(value = "0.00", message = "Precio inválido")
        @Digits(integer = 10, fraction = 2, message = "Precio inválido")
        BigDecimal price,
        @DecimalMin(value = "0.00", message = "Precio de oferta inválido")
        @Digits(integer = 10, fraction = 2, message = "Precio de oferta inválido")
        BigDecimal salePrice,
        @Min(value = 0, message = "Stock inválido")
        int stock,
        @Min(value = 0, message = "Stock crítico inválido")
        int criticalStock,
        @NotNull(message = "Categoría requerida")
        Long categoryId,
        @Pattern(regexp = "M|NM|VG\\+|VG", message = "Condición inválida")
        String condition,
        @Pattern(regexp = "LP 12\"|7\"|Doble LP|Box Set", message = "Formato inválido")
        String format,
        @Size(max = 20, message = "Máximo 20 caracteres")
        String weight,
        @Pattern(regexp = "33⅓ RPM|45 RPM", message = "RPM inválido")
        String rpm,
        Integer releaseYear,
        @Size(max = 100, message = "Máximo 100 caracteres")
        String label,
        @Size(max = 100, message = "Máximo 100 caracteres")
        String country,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color inválido")
        String coverColor,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color inválido")
        String coverTextColor,
        @Size(max = 500, message = "Máximo 500 caracteres")
        String imageUrl,
        boolean used,
        boolean featured,
        Long sellerId,
        List<@Valid TrackRequest> tracks
) {
}
