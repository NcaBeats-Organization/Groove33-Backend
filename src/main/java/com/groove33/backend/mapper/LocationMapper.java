package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.AddressResponse;
import com.groove33.backend.dto.response.ComunaResponse;
import com.groove33.backend.dto.response.RegionResponse;
import com.groove33.backend.entity.Address;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.Region;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    RegionResponse toResponse(Region region);

    @Mapping(target = "regionId", source = "region.id")
    ComunaResponse toResponse(Comuna comuna);

    @Mapping(target = "regionId", source = "comuna.region.id")
    @Mapping(target = "regionName", source = "comuna.region.name")
    @Mapping(target = "comunaId", source = "comuna.id")
    @Mapping(target = "comunaName", source = "comuna.name")
    @Mapping(target = "isDefault", expression = "java(address.isDefault())")
    AddressResponse toResponse(Address address);
}
