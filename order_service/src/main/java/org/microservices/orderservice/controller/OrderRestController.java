package org.microservices.orderservice.controller;

import lombok.RequiredArgsConstructor; // Génère un constructeur pour l'injection de dépendances
import org.microservices.orderservice.dto.OrderRequest;          // Les données envoyées par le client pour passer une commande
import org.microservices.orderservice.entities.Order;            // L'entité représentant une commande
import org.microservices.orderservice.service.OrderService;      // Le service order (logique métier)
import java.util.List; // Permet de retourner des listes de commandes
import java.util.Map;  // Permet de retourner une petite réponse clé/valeur pour le statut

// --- Importations Spring Web ---
import org.springframework.http.HttpStatus;                 // Contient les codes de réponse HTTP
import org.springframework.web.bind.annotation.*;           // Importe toutes les annotations REST

// Indique que cette classe est un contrôleur REST
@RestController
// La route racine de ce contrôleur
@RequestMapping("/orders")
// Injecter automatiquement le OrderService via son constructeur
@RequiredArgsConstructor
public class OrderRestController {

    // Dépendance vers la couche Service qui exécute la logique métier
    private final OrderService service;

    // POST /orders : crée une nouvelle commande (elle sera CONFIRMED si toutes les vérifications passent)
    @PostMapping
    // Renvoie le code HTTP 201 (Created) en cas de succès au lieu du 200 par défaut
    @ResponseStatus(HttpStatus.CREATED)
    // Récupère le JSON reçu et le transforme en objet OrderRequest (@RequestBody)
    public Order create(@RequestBody OrderRequest request) {
        return service.createOrder(request);
    }

    // GET /orders : récupère et renvoie la liste de toutes les commandes
    @GetMapping
    public List<Order> findAll() {
        return service.findAll();
    }

    // GET /orders/{id} : récupère une commande par son ID
    @GetMapping("/{id}")
    public Order findById(@PathVariable Long id) { // Extraire l'ID directement depuis l'URL
        return service.findById(id);
    }

    // GET /orders/customer/{customerId} : récupère toutes les commandes d'un client (quel que soit leur statut)
    @GetMapping("/customer/{customerId}")
    public List<Order> findByCustomer(@PathVariable Long customerId) {
        return service.findByCustomer(customerId);
    }

    // GET /orders/status/{status} : récupère les commandes ayant un statut donné (CONFIRMED, SHIPPED ou CANCELLED)
    @GetMapping("/status/{status}")
    public List<Order> findByStatus(@PathVariable String status) { // Le statut est lu comme texte puis vérifié dans le service
        return service.findByStatus(status);
    }

    // GET /orders/{id}/status : renvoie uniquement le statut d'une commande (pour savoir si elle a été expédiée)
    @GetMapping("/{id}/status")
    public Map<String, Object> getStatus(@PathVariable Long id) {
        return Map.of("orderId", id, "status", service.getStatus(id));
    }

    // PUT /orders/{id}/ship : passe la commande de CONFIRMED à SHIPPED
    @PutMapping("/{id}/ship")
    public Order ship(@PathVariable Long id) {
        return service.shipOrder(id);
    }

    // PUT /orders/{id}/cancel : passe la commande de CONFIRMED à CANCELLED et remet le stock dans product-service
    @PutMapping("/{id}/cancel")
    public Order cancel(@PathVariable Long id) {
        return service.cancelOrder(id);
    }
}