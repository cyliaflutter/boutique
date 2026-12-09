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

import org.microservices.orderservice.entities.Order;            // L'entité Order manipulée par ce repository
import org.microservices.orderservice.entities.OrderStatus;      // Les statuts possibles d'une commande
import org.springframework.data.jpa.repository.JpaRepository;    // Fournit les opérations CRUD prêtes à l'emploi
import org.springframework.stereotype.Repository;                // Indique que cette interface gère l'accès aux données

import java.util.List; // Permet de retourner des listes de commandes

// Interface d'accès à la table "orders" : Spring Data JPA génère l'implémentation tout seul
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Toutes les commandes d'un client, triées par ID croissant
    List<Order> findByCustomerIdOrderByIdAsc(Long customerId);

    // Les commandes d'un client ayant un statut précis, triées par ID croissant
    List<Order> findByCustomerIdAndStatusOrderByIdAsc(Long customerId, OrderStatus status);

    // Toutes les commandes ayant un statut précis (ex: SHIPPED), triées par ID croissant
    List<Order> findByStatusOrderByIdAsc(OrderStatus status);
}