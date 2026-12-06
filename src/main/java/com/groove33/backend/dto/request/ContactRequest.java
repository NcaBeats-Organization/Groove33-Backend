package com.groove33.backend.dto.request;

import com.groove33.backend.validation.AllowedEmailDomain;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "Nombre requerido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String name,
        @NotBlank(message = "Correo requerido")
        @Email(message = "Correo inválido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        @AllowedEmailDomain
        String email,
        @NotBlank(message = "Asunto requerido")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String subject,
        @NotBlank(message = "Comentario requerido")
        @Size(max = 500, message = "Máximo 500 caracteres")
        String message
) {
}
