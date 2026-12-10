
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

    @NotNull
    private Long customerId;

    @NotNull
    private Long productId;
    //les autres attributs metier de la commande (order)

    @Min(1)
    private int quantity;

    @PositiveOrZero
    private double totalPrice;

    @NotNull
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    //le timestamp de la creation( pour le suivi de la commande et géstion des deadline , priorités...)
    private LocalDateTime createdAt;

    //cette annotation JPA permet d'indiquer que la méthode onCreate() qui ajoute la date et heure, doit être exécutée automatiquement juste avant l'ajout d'une commande.
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
