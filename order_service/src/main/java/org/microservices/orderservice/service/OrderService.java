package org.microservices.orderservice.service;

import feign.FeignException;                                      // Exception levée quand un appel Feign vers un autre service échoue
import lombok.RequiredArgsConstructor;                            // Génère un constructeur pour l'injection de dépendances
import lombok.extern.slf4j.Slf4j;                                 // Fournit un logger "log" pour afficher les erreurs dans la console
import org.microservices.orderservice.clients.CustomerRestClient; // Client Feign pour appeler customer-service
import org.microservices.orderservice.clients.ProductRestClient;  // Client Feign pour appeler product-service
import org.microservices.orderservice.dto.OrderRequest;           // Les données envoyées par le client (customerId, productId, quantity)
import org.microservices.orderservice.dto.ProductDTO;            // La copie réduite d'un produit reçue depuis product-service
import org.microservices.orderservice.entities.Order;             // L'entité représentant une commande
import org.microservices.orderservice.entities.OrderStatus;       // Les statuts possibles d'une commande
import org.microservices.orderservice.repositories.OrderRepository; // Accès à la base de données des commandes

// --- Importations Spring ---
import org.springframework.http.HttpStatus;                       // Contient les codes de réponse HTTP
import org.springframework.stereotype.Service;                    // Indique que cette classe contient la logique métier
import org.springframework.web.server.ResponseStatusException;    // Permet de renvoyer une erreur HTTP avec un message clair

import java.time.LocalDateTime; // Pour enregistrer la date de création de la commande
import java.util.List;          // Permet de retourner des listes de commandes

// Active le logger "log" (Lombok)
@Slf4j
// Indique que cette classe est un service (couche métier)
@Service
// Injecter automatiquement les dépendances ci-dessous via le constructeur
@RequiredArgsConstructor
public class OrderService {

    // Dépendance vers le repository pour lire et écrire les commandes dans MySQL
    private final OrderRepository repository;
    // Dépendance vers customer-service (appelé avec OpenFeign)
    private final CustomerRestClient customerClient;
    // Dépendance vers product-service (appelé avec OpenFeign)
    private final ProductRestClient productClient;

    // Renvoie la liste de toutes les commandes
    public List<Order> findAll() {
        return repository.findAll();
    }

    // Renvoie une commande par son ID, ou une erreur 404 si elle n'existe pas
    public Order findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Order " + id + " does not exist"));
    }

    // Crée une commande : on vérifie tout avant, et rien n'est enregistré si une étape échoue
    public Order createOrder(OrderRequest req) {
        // 0. Validation des champs : un message clair par champ
        if (req.getCustomerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        if (req.getProductId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productId is required");
        }
        if (req.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "quantity must be greater than 0 (received: " + req.getQuantity() + ")");
        }

        // 1. Le client doit exister (appel à customer-service)
        try {
            customerClient.getCustomer(req.getCustomerId());
        } catch (FeignException.NotFound e) {
            // customer-service a répondu 404 : le client n'existe pas
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Customer " + req.getCustomerId() + " does not exist");
        } catch (FeignException e) {
            // Autre problème (service arrêté, timeout...) : on ne peut pas vérifier le client
            log.error("customer-service call failed", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Customer service is unavailable, please try again later");
        }

        // 2. Le produit doit exister (appel à product-service), on récupère aussi son prix et son stock
        ProductDTO product;
        try {
            product = productClient.getProduct(req.getProductId());
        } catch (FeignException.NotFound e) {
            // product-service a répondu 404 : le produit n'existe pas
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Product " + req.getProductId() + " does not exist");
        } catch (FeignException e) {
            log.error("product-service call failed", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Product service is unavailable, please try again later");
        }

        // 3. Le stock doit être suffisant, sinon la commande est refusée directement
        if (product.getStock() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Product " + req.getProductId() + " is out of stock");
        }
        if (product.getStock() < req.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Not enough stock for product " + req.getProductId()
                            + ": requested " + req.getQuantity()
                            + ", only " + product.getStock() + " available");
        }

        // 4. On réserve le stock (cela modifie les données d'un AUTRE service)
        try {
            productClient.reserve(req.getProductId(), req.getQuantity());
        } catch (FeignException.Conflict e) {
            // Quelqu'un d'autre a pris le stock entre la vérification et la réservation
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Not enough stock for product " + req.getProductId()
                            + ": another order took it first, please retry");
        } catch (FeignException e) {
            log.error("stock reservation failed", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not reserve stock because the product service failed, no order was created");
        }

        // 5. On enregistre la commande ; si ça échoue, on annule l'étape 4 (compensation)
        try {
            Order order = new Order();
            order.setCustomerId(req.getCustomerId());
            order.setProductId(req.getProductId());
            order.setQuantity(req.getQuantity());
            order.setTotalPrice(product.getPrice() * req.getQuantity()); // Calculé ici, jamais envoyé par le client
            order.setStatus(OrderStatus.CONFIRMED);                      // Tout est cohérent : la commande est acceptée
            order.setCreatedAt(LocalDateTime.now());
            return repository.save(order);
        } catch (Exception saveError) {
            log.error("saving the order failed", saveError);
            try {
                // On remet le stock réservé à l'étape 4 dans product-service
                productClient.release(req.getProductId(), req.getQuantity());
            } catch (Exception releaseError) {
                // Cas grave : ni la commande ni la libération du stock n'ont marché
                log.error("STOCK LEAK: could not release {} x product {}",
                        req.getQuantity(), req.getProductId(), releaseError);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Order could not be saved and the stock could NOT be released ("
                                + req.getQuantity() + " x product " + req.getProductId()
                                + "), please contact support");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Order could not be saved (database error), the reserved stock was released");
        }
    }

    // ------------------------------------------------------------------
    // Cycle de vie après la création : CONFIRMED -> SHIPPED  ou  CONFIRMED -> CANCELLED
    // (une commande REJECTED n'est jamais enregistrée : createOrder lève une erreur avant)
    // ------------------------------------------------------------------

    // Annule une commande CONFIRMED et remet le stock dans product-service
    public Order cancelOrder(Long id) {
        Order order = findById(id); // 404 si la commande n'existe pas
        // On ne peut annuler qu'une commande encore CONFIRMED (pas SHIPPED, ni déjà CANCELLED)
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order " + id + " cannot be cancelled: its status is " + order.getStatus()
                            + " (only CONFIRMED orders can be cancelled)");
        }

        // On rend d'abord le stock : si ça échoue, la commande reste CONFIRMED
        try {
            productClient.release(order.getProductId(), order.getQuantity());
        } catch (FeignException e) {
            log.error("stock release failed while cancelling order {}", id, e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not give the stock back because the product service failed, the order was not cancelled");
        }

        // Puis on enregistre le nouveau statut ; si ça échoue, on reprend le stock (compensation)
        try {
            order.setStatus(OrderStatus.CANCELLED);
            return repository.save(order);
        } catch (Exception saveError) {
            log.error("saving the cancelled order {} failed", id, saveError);
            try {
                // On re-réserve le stock qu'on vient de rendre, pour rester cohérent avec la commande
                productClient.reserve(order.getProductId(), order.getQuantity());
            } catch (Exception reserveError) {
                // Cas grave : la commande est toujours CONFIRMED mais le stock a été rendu
                log.error("STOCK MISMATCH: order {} still CONFIRMED but {} x product {} was released",
                        id, order.getQuantity(), order.getProductId(), reserveError);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Order could not be cancelled and the stock state is inconsistent, please contact support");
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Order could not be cancelled (database error), it is still CONFIRMED");
        }
    }

    // Marque une commande CONFIRMED comme expédiée (elle ne pourra plus être annulée)
    public Order shipOrder(Long id) {
        Order order = findById(id); // 404 si la commande n'existe pas
        // On ne peut expédier qu'une commande CONFIRMED
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order " + id + " cannot be shipped: its status is " + order.getStatus()
                            + " (only CONFIRMED orders can be shipped)");
        }
        order.setStatus(OrderStatus.SHIPPED);
        return repository.save(order);
    }

    // ------------------------------------------------------------------
    // Consultations
    // ------------------------------------------------------------------

    // Renvoie uniquement le statut d'une commande
    public OrderStatus getStatus(Long id) {
        return findById(id).getStatus();
    }

    // Renvoie toutes les commandes d'un client, après avoir vérifié que le client existe
    public List<Order> findByCustomer(Long customerId) {
        try {
            customerClient.getCustomer(customerId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Customer " + customerId + " does not exist");
        } catch (FeignException e) {
            log.error("customer-service call failed", e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Customer service is unavailable, please try again later");
        }
        return repository.findByCustomerIdOrderByIdAsc(customerId);
    }

    // Renvoie les commandes ayant un statut donné (CONFIRMED, SHIPPED ou CANCELLED)
    public List<Order> findByStatus(String rawStatus) {
        OrderStatus status;
        try {
            // On accepte les minuscules : "shipped" devient SHIPPED
            status = OrderStatus.valueOf(rawStatus.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // Le texte reçu ne correspond à aucun statut
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unknown status '" + rawStatus + "'. Allowed values: CONFIRMED, SHIPPED, CANCELLED");
        }
        // Les commandes rejetées ne sont pas enregistrées, donc inutile de les chercher
        if (status == OrderStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Rejected orders are not stored, so there is nothing to list. "
                            + "Allowed values: CONFIRMED, SHIPPED, CANCELLED");
        }
        return repository.findByStatusOrderByIdAsc(status);
    }
}