package org.microservices.orderservice.entities;


// cette classe définie les vaeurs possible de l'état de l'objet order
// on limite les valeurs accepté par ce champs pour eviter les erreurs

public enum OrderStatus {
    CONFIRMED,   // accepted, stock reserved, not shipped yet (can still be cancelled)
    SHIPPED,     // on its way (can no longer be cancelled)
    CANCELLED,  // cancelled by the customer, stock given back
    REJECTED
}