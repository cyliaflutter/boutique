package org.microservices.review_service.clients;

import org.microservices.review_service.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Cette interface permet d'effectuer des appels HTTP vers le service product-service en utilisant Spring Cloud OpenFeign.

@FeignClient(name = "product-service") // Cette annotation permet de déclarer cette interface comme un client HTTP Feign.
// Ici, le client va envoyer les requêtes au service product-service.

public interface ProductClient {

    // Cette méthode permet de récupérer les informations relatives à un manga selon son identifiant.
    @GetMapping("/products/{id}")
    ProductDto getById(@PathVariable("id") Long id);
}