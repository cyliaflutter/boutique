package org.microservices.orderservice.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Only ids of other services' data are stored, never their objects.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private Long customerId;
    private Long productId;
    private int quantity;
    private double totalPrice;
    private OrderStatus status;
    private LocalDateTime createdAt;
}
