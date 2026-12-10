/** package org.microservices.customer_service.repositories;

import org.microservices.customer_service.entities.Customer;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
**/

/**
 * In-memory stand-in for a JpaRepository (no persistence for now).
 * The method names match JpaRepository, so switching to JPA later
 * only means turning this class into an interface.
 */

/**
@Repository
public class CustomerRepository {

    private final Map<Long, Customer> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Customer> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Customer::getId))
                .toList();
    }

    public Optional<Customer> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Customer save(Customer customer) {
        if (customer.getId() == null) {
            customer.setId(sequence.incrementAndGet());
        }
        store.put(customer.getId(), customer);
        return customer;
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public long count() {
        return store.size();
    }

    public List<Customer> findByNameContainingIgnoreCase(String name) {
        String needle = name.toLowerCase();
        return findAll().stream()
                .filter(c -> ((c.getFirstName() == null ? "" : c.getFirstName()) + " "
                        + (c.getLastName() == null ? "" : c.getLastName()))
                        .toLowerCase().contains(needle))
                .toList();
    }
}

 */

package org.microservices.customer_service.repositories;

import org.microservices.customer_service.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// L'interface hérite de JpaRepository, qui permet de récupérer les méthodes effectuant les opérations CRUD.

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    // On ajoute d'autres méthodes personnalisées.
    // L'annotation @Query permet de définir une requête à exécuter sur la base de donnée, dans notre cas la requête permet de chercher des clients selon leur nom ou prénom
    @Query("""
            SELECT c FROM Customer c
            WHERE LOWER(CONCAT(COALESCE(c.firstName, ''), ' ', COALESCE(c.lastName, '')))
                  LIKE LOWER(CONCAT('%', :name, '%'))
            """)
    List<Customer> findByNameContainingIgnoreCase(@Param("name") String name);
}
