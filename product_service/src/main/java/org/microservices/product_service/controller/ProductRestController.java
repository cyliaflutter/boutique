package org.microservices.product_service.controller;

import java.util.List;
import jakarta.validation.Valid;

import org.microservices.product_service.model.Product;
import org.microservices.product_service.service.ProductService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductRestController {

    private final ProductService service;

    public ProductRestController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<Product> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Product findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @PostMapping
    public Product create(@Valid @RequestBody Product product) {
        return service.create(product);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable("id") Long id,
                          @Valid @RequestBody Product product) {
        return service.update(id, product);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable("id") Long id) {
        return service.delete(id);
    }

    @GetMapping("/genre/{genre}")
    public List<Product> byGenre(@PathVariable("genre") String genre) {
        return service.findByGenre(genre);
    }

    @GetMapping("/search")
    public List<Product> search(@RequestParam("title") String title) {
        return service.search(title);
    }

    @PutMapping("/{id}/reserve")
    public Product reserve(@PathVariable("id") Long id,
                           @RequestParam("quantity") int quantity) {
        return service.reserve(id, quantity);
    }

    @PutMapping("/{id}/release")
    public Product release(@PathVariable("id") Long id,
                           @RequestParam("quantity") int quantity) {
        return service.release(id, quantity);
    }
}