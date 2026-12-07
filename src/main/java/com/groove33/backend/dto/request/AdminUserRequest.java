package com.groove33.backend.dto.request;

import com.groove33.backend.entity.Role;
import com.groove33.backend.validation.AllowedEmailDomain;
import com.groove33.backend.validation.ValidRun;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AdminUserRequest(
        @NotBlank(message = "Correo requerido")
        @Email(message = "Correo inválido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        @AllowedEmailDomain
        String email,
        @Size(min = 4, max = 10, message = "Entre 4 y 10 caracteres")
        String password,
        @NotNull(message = "Rol requerido")
        Role role,
        @NotBlank(message = "RUN requerido")
        @ValidRun
        String run,
        @NotBlank(message = "Nombre requerido")
        @Size(max = 50, message = "Máximo 50 caracteres")
        String firstName,
        @NotBlank(message = "Apellidos requeridos")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String lastName,
        @Size(max = 30, message = "Máximo 30 caracteres")
        @Pattern(regexp = "^\\+?[0-9 ()\\-]{8,30}$", message = "Teléfono inválido")
        String phone,
        @Past(message = "Fecha inválida") LocalDate birthDate,
        @NotNull(message = "Región requerida") Long regionId,
        @NotNull(message = "Comuna requerida") Long comunaId,
        @NotBlank(message = "Dirección requerida")
        @Size(max = 300, message = "Máximo 300 caracteres")
        String address,
        boolean active,
        boolean newsletterOptIn,
        boolean priceAlertsOptIn
) {
}
