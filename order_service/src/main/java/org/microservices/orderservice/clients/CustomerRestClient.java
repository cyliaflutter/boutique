package org.microservices.orderservice.clients;

import org.microservices.orderservice.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service", url = "${services.customer.url}")
public interface CustomerRestClient {

    @GetMapping("/customers/{id}")
    CustomerDTO getCustomer(@PathVariable("id") Long id);
}
