package org.microservices.orderservice.service;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.microservices.orderservice.clients.CustomerRestClient;
import org.microservices.orderservice.clients.ProductRestClient;
import org.microservices.orderservice.dto.OrderRequest;
import org.microservices.orderservice.dto.ProductDTO;
import org.microservices.orderservice.entities.Order;
import org.microservices.orderservice.entities.OrderStatus;
import org.microservices.orderservice.repositories.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final CustomerRestClient customerClient;
    private final ProductRestClient productClient;

    public List<Order> findAll() {
        return repository.findAll();
    }

    public Order findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + id + " not found"));
    }

    public Order createOrder(OrderRequest req) {
        if (req.getCustomerId() == null || req.getProductId() == null || req.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "customerId, productId and a quantity > 0 are required");
        }

        // 1. the customer must exist
        try {
            customerClient.getCustomer(req.getCustomerId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown customer " + req.getCustomerId());
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "customer-service unavailable");
        }

        // 2. the manga must exist
        ProductDTO product;
        try {
            product = productClient.getProduct(req.getProductId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown manga " + req.getProductId());
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "product-service unavailable");
        }

        // 3. enough stock?
        if (product.getStock() < req.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock");
        }

        // 4. reserve the stock (this changes data in ANOTHER service)
        try {
            productClient.reserve(req.getProductId(), req.getQuantity());
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not reserve stock");
        }

        // 5. save the order; if that fails, undo step 4 (compensation)
        try {
            Order order = new Order();
            order.setCustomerId(req.getCustomerId());
            order.setProductId(req.getProductId());
            order.setQuantity(req.getQuantity());
            order.setTotalPrice(product.getPrice() * req.getQuantity()); // computed here, never sent by the client
            order.setStatus(OrderStatus.CONFIRMED);
            order.setCreatedAt(LocalDateTime.now());
            return repository.save(order);
        } catch (Exception e) {
            productClient.release(req.getProductId(), req.getQuantity());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Order rejected, stock released");
        }
    }
}
