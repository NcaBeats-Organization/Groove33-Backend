package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.CartItemResponse;
import com.groove33.backend.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "slug", source = "product.slug")
    @Mapping(target = "title", source = "product.title")
    @Mapping(target = "artist", source = "product.artist")
    @Mapping(target = "condition", source = "product.condition")
    @Mapping(target = "sellerName", expression = "java(com.groove33.backend.common.SellerName.of(item.getProduct().getSeller()))")
    @Mapping(target = "coverColor", source = "product.coverColor")
    @Mapping(target = "coverTextColor", source = "product.coverTextColor")
    @Mapping(target = "imageUrl", source = "product.imageUrl")
    @Mapping(target = "price", source = "product.price")
    @Mapping(target = "finalPrice", expression = "java(com.groove33.backend.common.PriceCalculator.finalPrice(item.getProduct().getPrice(), item.getProduct().getSalePrice()))")
    @Mapping(target = "stock", source = "product.stock")
    @Mapping(target = "subtotal", expression = "java(com.groove33.backend.common.PriceCalculator.finalPrice(item.getProduct().getPrice(), item.getProduct().getSalePrice()).multiply(java.math.BigDecimal.valueOf(item.getQuantity())))")
    CartItemResponse toResponse(CartItem item);
}
