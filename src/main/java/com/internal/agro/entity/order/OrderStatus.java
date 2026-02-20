package com.internal.agro.entity.order;

public enum OrderStatus {
    CREATED,
    PROCESSING,
    SHIPPED,
    IN_TRANSIT,
    DELIVERED,
    IN_SORTING_CENTER,
    COMPLETED,
    CANCELLED,
    WAITING_FOR_HARVEST,
    READY_FOR_PICKUP
}
