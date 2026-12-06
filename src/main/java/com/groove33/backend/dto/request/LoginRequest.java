package com.groove33.backend.dto.request;

import com.groove33.backend.validation.AllowedEmailDomain;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Correo requerido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        @AllowedEmailDomain
        String email,
        @NotBlank(message = "Contraseña requerida")
        @Size(min = 4, max = 10, message = "Entre 4 y 10 caracteres")
        String password
) {
}
