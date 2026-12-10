package org.microservices.orderservice.clients;

import org.microservices.orderservice.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Client Feign pour appeler customer-service, le nom est résolu par Eureka
@FeignClient(name = "customer-service")
public interface CustomerRestClient {

    // On utilise la même route que dans customer-service pour demander un client par son ID
    @GetMapping("/customers/{id}")
    CustomerDTO getCustomer(@PathVariable("id") Long id);
}