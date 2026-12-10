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

<<<<<<< HEAD
// Entité qui représente une commande.
// On ne stocke que les IDs du client et du produit, jamais leurs objets complets.
=======
>>>>>>> 61c3b9b1b180197e9e4ab573b33c96e50aa464d9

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
<<<<<<< HEAD

    // Date et heure de création : utile pour suivre la commande et gérer les délais
    private LocalDateTime createdAt;

    // Appelée automatiquement juste avant l'insertion en base : remplit createdAt si elle est vide
=======
    //le timestamp de la creation( pour le suivi de la commande et géstion des deadline , priorités...)
    private LocalDateTime createdAt;

    //cette annotation JPA permet d'indiquer que la méthode onCreate() qui ajoute la date et heure, doit être exécutée automatiquement juste avant l'ajout d'une commande.
>>>>>>> 61c3b9b1b180197e9e4ab573b33c96e50aa464d9
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}