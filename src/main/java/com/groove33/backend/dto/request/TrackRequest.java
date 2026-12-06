package com.groove33.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrackRequest(
        @NotBlank(message = "Lado requerido")
        @Size(max = 2, message = "Lado inválido")
        String side,
        int position,
        @NotBlank(message = "Título requerido")
        @Size(max = 200, message = "Máximo 200 caracteres")
        String title,
        @Size(max = 10, message = "Duración inválida")
        String duration
) {
}
