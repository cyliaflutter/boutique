package org.microservices.customer_service.controller;

import lombok.RequiredArgsConstructor;
import org.microservices.customer_service.entities.Customer;
import org.microservices.customer_service.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerRestController {

    private final CustomerService service;

    @GetMapping
    public List<Customer> findAll() {
        return service.findAll();
    }

    // declared before /{id} for readability; Spring prefers the literal path anyway
    @GetMapping("/search")
    public List<Customer> search(@RequestParam String name) {
        return service.searchCustomers(name);
    }

    @GetMapping("/{id}")
    public Customer findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@Valid @RequestBody Customer customer) {
        return service.createCustomer(customer);
    }

    @PutMapping("/{id}")
    public Customer update(@Valid @PathVariable Long id, @RequestBody Customer data) {
        return service.update(id, data);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
