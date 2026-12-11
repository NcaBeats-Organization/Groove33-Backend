package com.groove33.backend.dto.request;

import com.groove33.backend.validation.AllowedEmailDomain;
import com.groove33.backend.validation.ValidRun;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminVendorRequest(
        @NotBlank(message = "Correo requerido")
        @Email(message = "Correo inválido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        @AllowedEmailDomain
        String email,
        @Size(min = 4, max = 10, message = "Entre 4 y 10 caracteres")
        String password,
        @NotBlank(message = "RUT requerido")
        @ValidRun
        String run,
        @NotBlank(message = "Nombre de tienda requerido")
        @Size(max = 120, message = "Máximo 120 caracteres")
        String companyName,
        @NotBlank(message = "Nombre requerido")
        @Size(max = 50, message = "Máximo 50 caracteres")
        String firstName,
        @NotBlank(message = "Apellidos requeridos")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String lastName,
        @NotBlank(message = "Teléfono requerido")
        @Size(max = 30, message = "Máximo 30 caracteres")
        @Pattern(regexp = "^\\+?[0-9 ()\\-]{8,30}$", message = "Teléfono inválido")
        String phone,
        Long regionId,
        Long comunaId,
        @Size(max = 300, message = "Máximo 300 caracteres")
        String address,
        boolean active
) {
}
