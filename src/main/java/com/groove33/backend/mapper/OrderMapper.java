package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.AdminOrderResponse;
import com.groove33.backend.dto.response.OrderItemResponse;
import com.groove33.backend.dto.response.OrderResponse;
import com.groove33.backend.dto.response.OrderStatusEventResponse;
import com.groove33.backend.dto.response.VendorOrderItemResponse;
import com.groove33.backend.dto.response.VendorOrderResponse;
import com.groove33.backend.entity.Order;
import com.groove33.backend.entity.OrderItem;
import com.groove33.backend.entity.OrderStatusEvent;
import com.groove33.backend.entity.PaymentStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

    @Mapping(target = "userId", source = "order.user.id")
    @Mapping(target = "customerEmail", source = "order.user.email")
    @Mapping(target = "shippingRegion", source = "order.shippingComuna.region.name")
    @Mapping(target = "shippingComuna", source = "order.shippingComuna.name")
    @Mapping(target = "paymentStatus", expression = "java(com.groove33.backend.entity.PaymentStatus.fromOrderStatus(order.getStatus()))")
    @Mapping(target = "items", source = "order.items")
    @Mapping(target = "statusHistory", source = "order.statusEvents")
    @Mapping(target = "paymentRedirectUrl", source = "paymentRedirectUrl")
    OrderResponse toResponse(Order order, String paymentRedirectUrl);

    @Mapping(target = "userId", source = "order.user.id")
    @Mapping(target = "customerEmail", source = "order.user.email")
    @Mapping(target = "shippingRegion", source = "order.shippingComuna.region.name")
    @Mapping(target = "shippingComuna", source = "order.shippingComuna.name")
    @Mapping(target = "paymentStatus", expression = "java(com.groove33.backend.entity.PaymentStatus.fromOrderStatus(order.getStatus()))")
    @Mapping(target = "items", source = "order.items")
    @Mapping(target = "statusHistory", source = "order.statusEvents")
    AdminOrderResponse toAdminResponse(Order order);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "slug", source = "product.slug")
    @Mapping(target = "imageUrl", source = "product.imageUrl")
    OrderItemResponse toItemResponse(OrderItem item);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "slug", source = "product.slug")
    @Mapping(target = "imageUrl", source = "product.imageUrl")
    VendorOrderItemResponse toVendorItemResponse(OrderItem item);

    List<OrderItemResponse> toItemResponses(List<OrderItem> items);

    List<VendorOrderItemResponse> toVendorItemResponses(List<OrderItem> items);

    OrderStatusEventResponse toStatusEventResponse(OrderStatusEvent event);

    default VendorOrderResponse toVendorResponse(Order order, Long sellerId) {
        List<OrderItem> ownItems = order.getItems().stream()
                .filter(item -> Objects.equals(sellerId, item.getSellerId()))
                .toList();
        BigDecimal vendorSubtotal = ownItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int vendorUnits = ownItems.stream().mapToInt(OrderItem::getQuantity).sum();
        return new VendorOrderResponse(
                order.getOrderNumber(),
                order.getStatus(),
                PaymentStatus.fromOrderStatus(order.getStatus()),
                order.getCreatedAt(),
                order.getStatusChangedAt(),
                vendorSubtotal,
                vendorUnits,
                toVendorItemResponses(ownItems),
                order.getStatusEvents().stream().map(this::toStatusEventResponse).toList()
        );
    }
}
