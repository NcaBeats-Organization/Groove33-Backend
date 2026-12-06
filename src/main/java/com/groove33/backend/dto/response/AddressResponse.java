package com.groove33.backend.dto.response;

public record AddressResponse(
        Long id,
        String label,
        String recipient,
        String phone,
        String street,
        Long regionId,
        String regionName,
        Long comunaId,
        String comunaName,
        boolean isDefault
) {
}
