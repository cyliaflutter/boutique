package org.microservices.orderservice.clients;

import org.microservices.orderservice.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Contract to agree with B: these 3 endpoints on product-service.
@FeignClient(name = "product-service", url = "${services.product.url}")
public interface ProductRestClient {

    @GetMapping("/products/{id}")
    ProductDTO getProduct(@PathVariable("id") Long id);

    @PutMapping("/products/{id}/reserve")
    ProductDTO reserve(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

    @PutMapping("/products/{id}/release")
    ProductDTO release(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
}
