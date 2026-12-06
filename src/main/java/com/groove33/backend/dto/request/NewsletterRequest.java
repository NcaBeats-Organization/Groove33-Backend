package com.groove33.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewsletterRequest(
        @NotBlank(message = "Correo requerido")
        @Email(message = "Correo inválido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String email
) {
}
