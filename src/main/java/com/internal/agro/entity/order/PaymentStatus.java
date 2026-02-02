package com.internal.agro.entity.order;

public enum PaymentStatus {
    PENDING, // Payment not yet made
    PAID, // Payment received
    ESCROWED, // Money held in marketplace balance
    REFUNDED, // Money returned to customer
    RELEASED_TO_FARMER, // Payout completed to farmer
    FAILED, // Payment failed
    CANCELLED // Order/payment cancelled
}
