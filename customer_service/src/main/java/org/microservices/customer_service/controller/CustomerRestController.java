package org.microservices.customer_service.controller;

import lombok.RequiredArgsConstructor; // Génère un constructeur pour l'injection de dépendances
import org.microservices.customer_service.entities.Customer;     // L'entité représentant un client
import org.microservices.customer_service.service.CustomerService; // Le service customer
import java.util.List; // Permet de retourner des listes de clients
import java.util.Map;  // Permet de recevoir les champs modifiés sous forme clé/valeur pour le PATCH

// --- Importations Spring Web & Validation ---
import org.springframework.http.HttpStatus;                 // Contient les codes de réponse HTTP
import org.springframework.web.bind.annotation.*;           // Importe toutes les annotations REST
import jakarta.validation.Valid;                            // Vérification automatique des contraintes sur le JSON reçu

// Indique que cette classe est un contrôleur REST
@RestController
// La route racine de ce contrôleur
@RequestMapping("/customers")
// Injecter automatiquement le CustomerService via son constructeur
@RequiredArgsConstructor
public class CustomerRestController {

    // Dépendance vers la couche Service qui exécute la logique métier
    private final CustomerService service;

    // GET /customers : récupère et renvoie la liste de tous les clients
    @GetMapping
    public List<Customer> findAll() {
        return service.findAll();
    }

    // GET /customers/search?name=... : recherche des clients par nom
    @GetMapping("/search")
    public List<Customer> search(@RequestParam String name) { //passer le 'name' comme paramètre dans l'URL
        return service.searchCustomers(name);
    }

    // GET /customers/{id} : récupère un client par son ID
    @GetMapping("/{id}")
    public Customer findById(@PathVariable Long id) { //Extraire l'ID directement depuis l'URL
        return service.findById(id);
    }

    // POST /customers : crée un nouveau client
    @PostMapping
    // Renvoie le code HTTP 201 (Created) en cas de succès au lieu du 200 par défaut
    @ResponseStatus(HttpStatus.CREATED)
    // Récupère le JSON reçu et le transforme en objet Customer (@RequestBody),
    // puis vérifie que ses infos sont valides (@Valid) avant de le créer
    public Customer create(@Valid @RequestBody Customer customer) {
        return service.createCustomer(customer);
    }

    // PUT /customers/{id} : remplace toutes les informations d'un client existant
    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @Valid @RequestBody Customer data) {//@Valid vérifie que tous les champs obligatoires sont présents
        return service.update(id, data);
    }

    // PATCH /customers/{id} : modifie uniquement les attributs envoyés dans la requête
    @PatchMapping("/{id}")
    public Customer patch(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        return service.patchCustomer(id, updates);
    }

    //DELETE /customers/{id} : supprime un client par son ID
    @DeleteMapping("/{id}")
    // Renvoie le code HTTP 204 (No Content) indiquant que la suppression a réussi sans corps de réponse
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
