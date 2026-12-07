package org.microservices.orderservice.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

// Small copy of customer-service's Customer: only what order-service needs.
@Data
@NoArgsConstructor
public class CustomerDTO {
    private Long id;
    private String firstName;
    private String lastName;
}