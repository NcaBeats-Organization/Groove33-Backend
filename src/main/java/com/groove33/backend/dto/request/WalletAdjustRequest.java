package com.groove33.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record WalletAdjustRequest(
        @NotNull(message = "Monto requerido") BigDecimal amount,
        @Size(max = 300, message = "Máximo 300 caracteres") String description
) {
}
