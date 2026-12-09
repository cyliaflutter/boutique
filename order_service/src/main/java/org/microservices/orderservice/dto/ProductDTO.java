package org.microservices.orderservice.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

// Field names must match product-service's JSON exactly (agree with B).
@Data
@NoArgsConstructor
public class ProductDTO {
    private Long id;
    private String title;
    private double price;
    private int stock;
}
