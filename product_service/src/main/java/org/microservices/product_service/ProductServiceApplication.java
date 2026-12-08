package org.microservices.product_service;

import org.microservices.product_service.model.Product;
import org.microservices.product_service.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initProducts(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Product("One Piece", "Eiichiro Oda", 1, "Shonen", 1200, 20));
                repository.save(new Product("One Piece", "Eiichiro Oda", 2, "Shonen", 1200, 15));
                repository.save(new Product("Naruto", "Masashi Kishimoto", 1, "Shonen", 1100, 18));
                repository.save(new Product("Death Note", "Tsugumi Ohba", 1, "Thriller", 1300, 10));
                repository.save(new Product("Attack on Titan", "Hajime Isayama", 1, "Action", 1400, 12));
                repository.save(new Product("Fullmetal Alchemist", "Hiromu Arakawa", 1, "Aventure", 1250, 8));
                repository.save(new Product("Vagabond", "Takehiko Inoue", 1, "Seinen", 1500, 5));
                repository.save(new Product("Fruits Basket", "Natsuki Takaya", 1, "Shojo", 1150, 3));
            }
        };
    }
}