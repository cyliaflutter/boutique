
package org.microservices.product_service.repository;

import java.util.List;
import org.microservices.product_service.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// L'interface hérite de JpaRepository, qui permet de récupérer les méthodes effectuant les opérations CRUD.
public interface ProductRepository extends JpaRepository<Product, Long> {

    // On ajoute d'autres méthodes personnalisées.
    List<Product> findByGenre(String genre);

    List<Product> findByTitleContainingIgnoreCase(String title);

    // Décrémentation atomique : ne modifie rien si le stock est insuffisant.
    @Modifying(clearAutomatically = true)
    @Query("update Product p set p.stock = p.stock - :qty " +
            "where p.id = :id and p.stock >= :qty")
    int decreaseStock(@Param("id") Long id, @Param("qty") int qty);

    @Modifying(clearAutomatically = true)
    @Query("update Product p set p.stock = p.stock + :qty where p.id = :id")
    int increaseStock(@Param("id") Long id, @Param("qty") int qty);
}
