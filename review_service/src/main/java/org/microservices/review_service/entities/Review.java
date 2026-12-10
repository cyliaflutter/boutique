package org.microservices.review_service.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// utiliser lombok pour créer automatiquement les getters, setters et constructeur
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// représentation des données du service review dans la base de données

// Indique que cette classe correspond à une entité en base de données
@Entity
// Spécifie le nom de la table dans la base de données
@Table(name = "reviews")
// Génère automatiquement tous les getters, setters et méthodes utilitaires
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull // les attributs ne peuvent pas être vides
    private Long productId;

    @NotNull
    private Long customerId;

    @Min(1)
    @Max(5)
    private int rating; // Une note est une valeur entre 1 et 5

    @Size(max = 1000)
    @Column(length = 1000)
    private String comment;

    //le timestamp de l'ajout d'un avis
    private LocalDateTime createdAt;

    //cette annotation JPA permet d'indiquer que la méthode onCreate() qui ajoute la date et heure, doit être exécutée automatiquement juste avant l'ajout d'un avis.
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}