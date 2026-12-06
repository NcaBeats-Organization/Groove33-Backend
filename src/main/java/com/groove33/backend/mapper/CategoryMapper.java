package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.CategoryResponse;
import com.groove33.backend.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    @Mapping(target = "productCount", source = "productCount")
    CategoryResponse toResponse(Category category, long productCount);
}
