package org.microservices.orderservice.entities;

import jakarta.persistence.PrePersist;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Only ids of other services' data are stored, never their objects.

// Indique que cette classe correspond à une entité en base de données
@Entity
// Le nom de la table
@Table(name = "orders")
//générer les getters et setter automatiquement
@Data
// générer les constructeurs automatiquement
@NoArgsConstructor
@AllArgsConstructor

// définir l'objet order
public class Order {
    //indiquer l'attribut qui représente l'id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //stratégie d'incrémentation
    private Long id;
    // on utilise les ids des entités customer et order (pour faire relation entre eux)
    private Long customerId;
    private Long productId;
    //les autres attributs metier de la commande (order)
    private int quantity;
    private double totalPrice;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    //le timestap de la creation( pour le suivi de la commande et géstion des deadline , priorités...)
    private LocalDateTime createdAt;

    //denerer  le timestamp automatiquement grace a something idk
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}