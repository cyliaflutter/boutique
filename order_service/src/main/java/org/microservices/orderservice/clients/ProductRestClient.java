package org.microservices.orderservice.clients;

import org.microservices.orderservice.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Client Feign pour product-service : on consulte un produit et on gère son stock
@FeignClient(name = "product-service")
public interface ProductRestClient {

    // Récupère le produit (prix et stock) avant de créer la commande
    @GetMapping("/products/{id}")
    ProductDTO getProduct(@PathVariable("id") Long id);

    // Réserve la quantité demandée : diminue le stock du produit
    @PutMapping("/products/{id}/reserve")
    ProductDTO reserve(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

    // Remet le stock quand la commande échoue ou est annulée (compensation)
    @PutMapping("/products/{id}/release")
    ProductDTO release(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
}