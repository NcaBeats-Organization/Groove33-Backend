package com.groove33.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @Size(max = 50, message = "Máximo 50 caracteres") String label,
        @Size(max = 100, message = "Máximo 100 caracteres") String recipient,
        @Size(max = 30, message = "Máximo 30 caracteres") String phone,
        @NotBlank(message = "Dirección requerida")
        @Size(max = 300, message = "Máximo 300 caracteres")
        String street,
        @NotNull(message = "Región requerida") Long regionId,
        @NotNull(message = "Comuna requerida") Long comunaId,
        boolean isDefault
) {
}
