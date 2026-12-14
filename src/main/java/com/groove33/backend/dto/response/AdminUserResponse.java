package com.groove33.backend.dto.response;

import com.groove33.backend.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

public record AdminUserResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Long id,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String email,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Role role,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean active,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String run,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String firstName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String lastName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String companyName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String phone,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) LocalDate birthDate,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String address,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Long regionId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String regionName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) Long comunaId,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true) String comunaName,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean profileCompleted,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant createdAt
) {
}
