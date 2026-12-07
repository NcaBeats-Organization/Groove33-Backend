package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.OrderItemResponse;
import com.groove33.backend.dto.response.OrderResponse;
import com.groove33.backend.dto.response.OrderStatusEventResponse;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderItem;
import com.groove33.backend.entity.OrderStatusEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

    @Mapping(target = "userId", source = "order.user.id")
    @Mapping(target = "shippingRegion", source = "order.shippingComuna.region.name")
    @Mapping(target = "shippingComuna", source = "order.shippingComuna.name")
    @Mapping(target = "paymentStatus", expression = "java(com.groove33.backend.entity.PaymentStatus.fromOrderStatus(order.getStatus()))")
    @Mapping(target = "items", source = "order.items")
    @Mapping(target = "statusHistory", source = "order.statusEvents")
    @Mapping(target = "paymentRedirectUrl", source = "paymentRedirectUrl")
    OrderResponse toResponse(Order order, String paymentRedirectUrl);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "slug", source = "product.slug")
    @Mapping(target = "imageUrl", source = "product.imageUrl")
    OrderItemResponse toItemResponse(OrderItem item);

    List<OrderItemResponse> toItemResponses(List<OrderItem> items);

    OrderStatusEventResponse toStatusEventResponse(OrderStatusEvent event);
}
