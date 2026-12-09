package org.microservices.eurekaservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

// Serveur Eureka: l'annuaire où les microservices s'enregistrent pour pouvoir se retrouver par leur nom

@SpringBootApplication // Active la configuration automatique et le scan des composants
@EnableEurekaServer    // Indiquer que cette application est un serveur Eureka
public class EurekaServiceApplication {

    // Démarre l'application
    public static void main(String[] args) {
        SpringApplication.run(EurekaServiceApplication.class, args);
    }
}