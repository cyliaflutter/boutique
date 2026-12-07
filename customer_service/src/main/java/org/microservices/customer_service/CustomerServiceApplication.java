package org.microservices.customer_service;

import org.microservices.customer_service.entities.Customer;
import org.microservices.customer_service.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
        System.out.println("Customer Rest Service is running...");
    }

    @Bean
    CommandLineRunner initCustomers(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Customer("Amine", "Benali", "amine@example.test", "0555000001", "Tizi-Ouzou", "Tizi-Ouzou"));
                repository.save(new Customer("Sarah", "Haddad", "sarah@example.test", "0555000002", "Alger", "Bab Ezzouar"));
                repository.save(new Customer("Yacine", "Messaoudi", "yacine@example.test", "0555000003", "Boumerdes", "Boumerdes"));
            }
        };
    }
}
