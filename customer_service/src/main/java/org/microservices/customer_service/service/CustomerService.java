package org.microservices.customer_service.service; //définit le package

import lombok.RequiredArgsConstructor;  // Importer Lombok
import org.microservices.customer_service.entities.Customer;           // Importer L'entité client
import org.microservices.customer_service.repositories.CustomerRepository; // L'interface pour communiquer avec la BD
import java.util.List; // Pour manipuler les listes d'objets
import java.util.Map;  // Pour manipuler les maps

// --- Importations Spring Framework ---
import org.springframework.http.HttpStatus;                     // Contient les codes d'état HTTP
import org.springframework.stereotype.Service;                  // Indique à Spring que cette classe gère la logique métier
import org.springframework.web.server.ResponseStatusException;  // Renvoyer une erreur HTTP personnalisée au client

// Déclare cette classe comme un composant Service géré par Spring
@Service
// Génère un constructeur avec 'repository' en paramètre pour l'injecter automatiquement
@RequiredArgsConstructor
public class CustomerService {

    // Dépendance vers le repository pour exécuter les requêtes SQL
    private final CustomerRepository repository;

    // Récupère et retourne la liste complète de tous les clients
    public List<Customer> findAll() {
        return repository.findAll();
    }

    // Recherche un client par son ID : renvoyer une erreur 404 s'il n'existe pas
    public Customer findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " not found"));
    }

    // Crée et enregistrer un nouveau client en base de données
    public Customer createCustomer(Customer customer) {
        // Vérification manuelle du prénom (les autres champs sont gérés par @valid dans l'entité Customer)
        if (customer.getFirstName() == null || customer.getFirstName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required");
        }
        // Écrase tout ID éventuellement envoyé dans la requête HTTP
        // et force la génération automatique de l'ID pour éviter toute incohérence dans la BD
        customer.setId(null);
        // Sauvegarder le client dans la BD
        return repository.save(customer);
    }


    //Méthode pour mettre à jour toutes les informations d'un client existant
    public Customer update(Long id, Customer data) {
        // Vérifie d'abord que le client existe sinon déclenche une erreur 404
        Customer customer = findById(id);

        // Remplace les anciennes valeurs par les nouvelles données reçues
        customer.setFirstName(data.getFirstName());
        customer.setLastName(data.getLastName());
        customer.setEmail(data.getEmail());
        customer.setPhone(data.getPhone());
        customer.setWilaya(data.getWilaya());
        customer.setCity(data.getCity());
        customer.setAge(data.getAge());

        // Sauvegarde les modifications en base de données
        return repository.save(customer);
    }

    // Mise à jour partielle (PATCH) : modifie uniquement les attributs envoyés dans la requête
    public Customer patchCustomer(Long id, Map<String, Object> updates) {
        Customer customer = findById(id);

        if (updates.containsKey("firstName")) customer.setFirstName((String) updates.get("firstName"));
        if (updates.containsKey("lastName")) customer.setLastName((String) updates.get("lastName"));
        if (updates.containsKey("email")) customer.setEmail((String) updates.get("email"));
        if (updates.containsKey("phone")) customer.setPhone((String) updates.get("phone"));
        if (updates.containsKey("wilaya")) customer.setWilaya((String) updates.get("wilaya"));
        if (updates.containsKey("city")) customer.setCity((String) updates.get("city"));
        if (updates.containsKey("age")) customer.setAge((Integer) updates.get("age"));

        return repository.save(customer);
    }

    // Supprime un client par son ID
    public void delete(Long id) {
        // Vérifie que le client existe d'abord
        findById(id);
        //supprimer le client
        repository.deleteById(id);
    }

    // Recherche un client par son nom
    public List<Customer> searchCustomers(String name) {
        // Vérifie que la recherche contient au moins 2 caractères valides (pour affiner les résultats de recherche)
        if (name == null || name.trim().length() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter at least 2 characters");
        }
        // Exécute la recherche en BD en nettoyant les espaces inutiles
        return repository.findByNameContainingIgnoreCase(name.trim());
    }
}
