package com.groove33.backend.dto.request;

import com.groove33.backend.upload.UploadScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CompleteUploadRequest(
        @NotNull(message = "Scope requerido")
        UploadScope scope,
        @NotBlank(message = "Key requerida")
        String key
) {
}
