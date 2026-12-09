package org.microservices.gateway_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// API Gateway : point d'entrée unique qui redirige les requêtes des clients vers le bon microservice
@SpringBootApplication
public class GatewayServiceApplication {
    public static void main(String[] args) {

        SpringApplication.run(GatewayServiceApplication.class, args);
    }
}
