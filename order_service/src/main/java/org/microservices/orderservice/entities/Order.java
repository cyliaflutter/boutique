package org.microservices.orderservice.entities;

import jakarta.persistence.PrePersist;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Entité qui représente une commande.
// On ne stocke que les IDs du client et du produit, jamais leurs objets complets.

// Indique à JPA que cette classe correspond à une table de la base
@Entity
// Nom de la table dans order_db
@Table(name = "orders")
// Génère automatiquement les getters, setters, equals, hashCode et toString
@Data
// Génère un constructeur sans argument (obligatoire pour JPA)
@NoArgsConstructor
// Génère un constructeur avec tous les attributs
@AllArgsConstructor
public class Order {

    // Clé primaire, générée par la base (auto-incrément : 1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID du client, vérifié auprès de customer-service
    @NotNull
    private Long customerId;

    // ID du produit, vérifié auprès de product-service
    @NotNull
    private Long productId;

    // Nombre d'exemplaires commandés : au moins 1
    @Min(1)
    private int quantity;

    // Prix total = prix du produit x quantité, calculé par le service et jamais envoyé par le client
    @PositiveOrZero
    private double totalPrice;

    // Statut de la commande, stocké sous forme de texte (CONFIRMED, SHIPPED, CANCELLED)
    @NotNull
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    // Date et heure de création : utile pour suivre la commande et gérer les délais
    private LocalDateTime createdAt;

    // Appelée automatiquement juste avant l'insertion en base : remplit createdAt si elle est vide
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}