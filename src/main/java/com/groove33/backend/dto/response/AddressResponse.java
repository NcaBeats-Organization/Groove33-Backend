package com.groove33.backend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record AddressResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String label,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String recipient,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String phone,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String street,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long regionId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String regionName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long comunaId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String comunaName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean isDefault
) {
}
