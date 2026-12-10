package org.microservices.review_service.repositories;

import org.microservices.review_service.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    // L'interface hérite de JpaRepository, qui permet de récupérer les méthodes effectuant les opérations CRUD.

    // on ajoute d'autres méthodes personnalisées

    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);

    List<Review> findByCustomerId(Long customerId);

    boolean existsByCustomerIdAndProductId(Long customerId, Long productId);

    // l'annotation @Query permet de définir une requête à exécuter sur la base de donnée, dans notre cas la requête permet de calculer la moyenne des notes
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId")
    Double averageRatingByProductId(@Param("productId") Long productId);
}