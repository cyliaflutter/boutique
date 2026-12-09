/**
package org.microservices.orderservice.repositories;

import org.microservices.orderservice.entities.Order;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

In-memory stand-in for a JpaRepository (no persistence for now).
@Repository
public class OrderRepository {

    private final Map<Long, Order> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Order> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Order::getId))
                .toList();
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(sequence.incrementAndGet());
        }
        store.put(order.getId(), order);
        return order;
    }
}



package org.microservices.orderservice.repositories;

import org.microservices.orderservice.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

    List<Order> findAllByOrderByIdAsc();
}
 */
package org.microservices.orderservice.repositories;

import org.microservices.orderservice.entities.Order;
import org.microservices.orderservice.entities.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByIdAsc(Long customerId);

    List<Order> findByCustomerIdAndStatusOrderByIdAsc(Long customerId, OrderStatus status);
}