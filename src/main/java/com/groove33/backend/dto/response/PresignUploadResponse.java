package com.groove33.backend.dto.response;

import java.time.Instant;
import java.util.Map;

public record PresignUploadResponse(
        String uploadUrl,
        String key,
        String publicUrl,
        Instant expiresAt,
        Map<String, String> headers
) {
}
