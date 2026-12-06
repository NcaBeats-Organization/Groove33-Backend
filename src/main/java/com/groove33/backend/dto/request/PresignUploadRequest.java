package com.groove33.backend.dto.request;

import com.groove33.backend.upload.UploadScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PresignUploadRequest(
        @NotNull(message = "Scope requerido")
        UploadScope scope,
        @NotBlank(message = "Tipo de archivo requerido")
        String contentType,
        @Positive(message = "Tamaño inválido")
        long size
) {
}
