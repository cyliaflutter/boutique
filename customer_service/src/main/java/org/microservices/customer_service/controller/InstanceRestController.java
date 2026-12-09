package org.microservices.customer_service.controller;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Contrôleur pour visualiser le load balancing :
// il indique quelle instance de customer-service a répondu.
@RestController
public class InstanceRestController {

    // Donne accès à la configuration et aux propriétés de l'application
    private final Environment environment;

    // Injection de dépendances : Spring crée ce contrôleur au démarrage
    // et lui fournit automatiquement l'objet Environment (les configurations de démarrage)
    public InstanceRestController(Environment environment) {
        this.environment = environment;
    }

    // GET /customers/instance
    // Retourne le port de l'instance qui a traité la requête
    @GetMapping("/customers/instance")
    public String instance() {
        return "customer-service sur le port "
                + environment.getProperty("local.server.port");
    }
}