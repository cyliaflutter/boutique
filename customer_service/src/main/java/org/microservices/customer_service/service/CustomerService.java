package org.microservices.customer_service.service;

import lombok.RequiredArgsConstructor;
import org.microservices.customer_service.entities.Customer;
import org.microservices.customer_service.repositories.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;

    public List<Customer> findAll() {
        return repository.findAll();
    }

    // 404 when missing: order-service relies on this to reject unknown customers
    public Customer findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " not found"));
    }

    public Customer createCustomer(Customer customer) {
        if (customer.getFirstName() == null || customer.getFirstName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required");
        }
        customer.setId(null); // force a new id, ignore any id sent by the client
        return repository.save(customer);
    }

    public Customer update(Long id, Customer data) {
        Customer customer = findById(id);
        customer.setFirstName(data.getFirstName());
        customer.setLastName(data.getLastName());
        customer.setEmail(data.getEmail());
        customer.setPhone(data.getPhone());
        customer.setWilaya(data.getWilaya());
        customer.setCity(data.getCity());
        customer.setAge(data.getAge());
        return repository.save(customer);
    }

    public void delete(Long id) {
        findById(id); // 404 if missing
        repository.deleteById(id);
    }

    public List<Customer> searchCustomers(String name) {
        if (name == null || name.trim().length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter at least 3 characters");
        }
        return repository.findByNameContainingIgnoreCase(name.trim());
    }
}
