package org.microservices.orderservice.entities;

public enum OrderStatus {
    CONFIRMED,   // accepted, stock reserved, not shipped yet (can still be cancelled)
    SHIPPED,     // on its way (can no longer be cancelled)
    CANCELLED,  // cancelled by the customer, stock given back
    REJECTED
}