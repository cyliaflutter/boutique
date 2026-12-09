package org.microservices.orderservice.service;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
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
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Order " + id + " does not exist"));
    }

    public Order createOrder(OrderRequest req) {
        // 0. validation: one clear message per field
        if (req.getCustomerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        if (req.getProductId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productId is required");
        }
        if (req.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "quantity must be greater than 0 (received: " + req.getQuantity() + ")");
        }

        // 1. the customer must exist
        try {
            customerClient.getCustomer(req.getCustomerId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Customer " + req.getCustomerId() + " does not exist");
        } catch (FeignException e) {
            log.error("customer-service call failed", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Customer service is unavailable, please try again later");
        }

        // 2. the product must exist
        ProductDTO product;
        try {
            product = productClient.getProduct(req.getProductId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Product " + req.getProductId() + " does not exist");
        } catch (FeignException e) {
            log.error("product-service call failed", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Product service is unavailable, please try again later");
        }

        // 3. enough stock?
        if (product.getStock() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Product " + req.getProductId() + " is out of stock");
        }
        if (product.getStock() < req.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Not enough stock for product " + req.getProductId()
                            + ": requested " + req.getQuantity()
                            + ", only " + product.getStock() + " available");
        }

        // 4. reserve the stock (this changes data in ANOTHER service)
        try {
            productClient.reserve(req.getProductId(), req.getQuantity());
        } catch (FeignException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Not enough stock for product " + req.getProductId()
                            + ": another order took it first, please retry");
        } catch (FeignException e) {
            log.error("stock reservation failed", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not reserve stock because the product service failed, no order was created");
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
        } catch (Exception saveError) {
            log.error("saving the order failed", saveError);
            try {
                productClient.release(req.getProductId(), req.getQuantity());
            } catch (Exception releaseError) {
                log.error("STOCK LEAK: could not release {} x product {}",
                        req.getQuantity(), req.getProductId(), releaseError);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Order could not be saved and the stock could NOT be released ("
                                + req.getQuantity() + " x product " + req.getProductId()
                                + "), please contact support");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Order could not be saved (database error), the reserved stock was released");
        }
    }
}