package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.ProductResponse;
import com.groove33.backend.dto.response.ProductSummaryResponse;
import com.groove33.backend.dto.response.TrackResponse;
import com.groove33.backend.entity.Product;
import com.groove33.backend.entity.ProductTrack;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "categorySlug", source = "category.slug")
    @Mapping(target = "sellerId", source = "seller.id")
    @Mapping(target = "sellerName", expression = "java(com.groove33.backend.common.SellerName.of(product.getSeller()))")
    @Mapping(target = "finalPrice", expression = "java(com.groove33.backend.common.PriceCalculator.finalPrice(product.getPrice(), product.getSalePrice()))")
    @Mapping(target = "discountPercent", expression = "java(com.groove33.backend.common.PriceCalculator.discountPercent(product.getPrice(), product.getSalePrice()))")
    ProductSummaryResponse toSummary(Product product);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "categorySlug", source = "category.slug")
    @Mapping(target = "sellerId", source = "seller.id")
    @Mapping(target = "sellerName", expression = "java(com.groove33.backend.common.SellerName.of(product.getSeller()))")
    @Mapping(target = "finalPrice", expression = "java(com.groove33.backend.common.PriceCalculator.finalPrice(product.getPrice(), product.getSalePrice()))")
    @Mapping(target = "discountPercent", expression = "java(com.groove33.backend.common.PriceCalculator.discountPercent(product.getPrice(), product.getSalePrice()))")
    @Mapping(target = "tracks", source = "tracks")
    ProductResponse toResponse(Product product);

    TrackResponse toTrack(ProductTrack track);
    List<TrackResponse> toTracks(List<ProductTrack> tracks);
}
