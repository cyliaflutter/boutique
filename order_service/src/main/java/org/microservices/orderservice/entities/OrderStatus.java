package org.microservices.orderservice.entities;

// Les valeurs possibles du statut d'une commande.
// On limite le champ à ces valeurs pour éviter les statuts incorrects.

public enum OrderStatus {
    CONFIRMED,   // Commande acceptée, stock réservé, pas encore expédiée (peut encore être annulée)
    SHIPPED,     // Commande expédiée (ne peut plus être annulée)
    CANCELLED    // Commande annulée par le client, stock remis à product-service
}