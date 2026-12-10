package org.microservices.orderservice.controller;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Contrôleur de démonstration pour voir quelle instance de order-service a répondu
@RestController
public class InstanceRestController {

    // Donne accès aux propriétés de démarrage, dont le port réellement utilisé
    private final Environment environment;

    // Injection par constructeur : Spring fournit automatiquement l'objet Environment
    public InstanceRestController(Environment environment) {
        this.environment = environment;
    }

    // GET /orders/instance : renvoie le port de l'instance qui a traité la requête
    @GetMapping("/orders/instance")
    public String instance() {
        return "order-service sur le port "
                + environment.getProperty("local.server.port");
    }
}