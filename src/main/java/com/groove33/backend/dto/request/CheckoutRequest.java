package com.groove33.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotBlank(message = "Nombre requerido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String shippingRecipient,
        @Size(max = 30, message = "Máximo 30 caracteres")
        String shippingPhone,
        @NotBlank(message = "Dirección requerida")
        @Size(max = 300, message = "Máximo 300 caracteres")
        String shippingAddress,
        @NotBlank(message = "Ciudad requerida")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String shippingCity,
        @NotNull(message = "Región requerida")
        Long shippingRegionId,
        @NotNull(message = "Comuna requerida")
        Long shippingComunaId,
        @Size(max = 500, message = "Máximo 500 caracteres")
        String notes,
        boolean useWallet
) {
}
