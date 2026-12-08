package org.microservices.product_service.service;

import java.util.List;
import org.microservices.product_service.model.Product;
import org.microservices.product_service.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Manga introuvable : " + id));
    }

    public Product create(Product product) {
        validate(product);
        product.setId(null);
        return repository.save(product);
    }

    public Product update(Long id, Product data) {
        validate(data);
        Product product = findById(id);
        product.setTitle(data.getTitle());
        product.setAuthor(data.getAuthor());
        product.setVolume(data.getVolume());
        product.setGenre(data.getGenre());
        product.setPrice(data.getPrice());
        product.setStock(data.getStock());
        return repository.save(product);
    }

    public boolean delete(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    public List<Product> findByGenre(String genre) {
        return repository.findByGenre(genre);
    }

    public List<Product> search(String title) {
        if (title == null || title.trim().length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Saisir au moins 3 caractères");
        }
        return repository.findByTitleContainingIgnoreCase(title.trim());
    }

    // Appelé par order-service (Feign) : retire "quantity" exemplaires du stock
    @Transactional
    public Product reserve(Long id, int quantity) {
        checkQuantity(quantity);
        findById(id); // 404 si le manga n'existe pas
        int updated = repository.decreaseStock(id, quantity);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuffisant pour le manga " + id);
        }
        return findById(id);
    }

    // Appelé par order-service en cas d'échec : remet le stock
    @Transactional
    public Product release(Long id, int quantity) {
        checkQuantity(quantity);
        findById(id);
        repository.increaseStock(id, quantity);
        return findById(id);
    }

    private void checkQuantity(int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La quantité doit être positive");
        }
    }

    private void validate(Product p) {
        if (p.getTitle() == null || p.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le titre est obligatoire");
        }
        if (p.getPrice() < 0 || p.getStock() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Prix et stock doivent être positifs");
        }
    }
}