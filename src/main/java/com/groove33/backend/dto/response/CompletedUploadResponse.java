package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record CompletedUploadResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String key,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String publicUrl
) {
}
