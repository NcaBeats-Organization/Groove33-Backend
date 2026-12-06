package com.groove33.backend.entity;

public enum PaymentStatus {
    PENDING, SUCCEEDED, FAILED, CANCELLED, REFUNDED;

    public static PaymentStatus fromOrderStatus(OrderStatus status) {
        if (status == null) return PENDING;
        return switch (status) {
            case PENDING_PAYMENT -> PENDING;
            case PAID, PREPARING, SHIPPED, IN_TRANSIT, DELIVERED -> SUCCEEDED;
            case PAYMENT_FAILED -> FAILED;
            case CANCELLED -> CANCELLED;
            case REFUNDED -> REFUNDED;
        };
    }
}
