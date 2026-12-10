package org.microservices.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

// Point d'entrée de order-service
@SpringBootApplication
// Active OpenFeign : il cherche les interfaces annotées @FeignClient et crée leurs implémentations
@EnableFeignClients
public class OrderServiceApplication {

    public static void main(String[] args) {
        // Démarre l'application
        SpringApplication.run(OrderServiceApplication.class, args);
        System.out.println("Order Service is running...");
    }
}