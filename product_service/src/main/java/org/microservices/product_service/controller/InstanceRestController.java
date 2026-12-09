package org.microservices.product_service.controller;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Load balancer demo: shows which instance answered. Can be removed afterwards.
@RestController
public class InstanceRestController {

    private final Environment environment;

    public InstanceRestController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/products/instance")
    public String instance() {
        return "product-service sur le port "
                + environment.getProperty("local.server.port");
    }
}
