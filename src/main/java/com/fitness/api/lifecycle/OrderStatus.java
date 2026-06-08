package com.fitness.api.lifecycle;

public enum OrderStatus {
    CREATED,
    PENDING_PAYMENT,
    PAID,
    FULFILLED,
    COMPLETED,
    REFUND_REQUESTED,
    PARTIALLY_REFUNDED,
    REFUNDED,
    CANCELLED
}
