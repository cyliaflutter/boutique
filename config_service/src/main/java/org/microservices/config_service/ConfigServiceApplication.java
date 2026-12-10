package org.microservices.config_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

// Serveur de configuration : il fournit leurs propriétés aux services métier
@SpringBootApplication
// Active le Config Server
@EnableConfigServer
public class ConfigServiceApplication {

    // Point d'entrée de l'application
    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}
