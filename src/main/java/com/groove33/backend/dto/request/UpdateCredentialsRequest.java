package com.groove33.backend.dto.request;

import com.groove33.backend.validation.AllowedEmailDomain;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCredentialsRequest(
        @NotBlank(message = "Correo requerido")
        @Email(message = "Correo inválido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        @AllowedEmailDomain
        String email,
        @NotBlank(message = "Contraseña actual requerida")
        String currentPassword,
        @Size(min = 4, max = 10, message = "Entre 4 y 10 caracteres")
        String newPassword
) {
}
