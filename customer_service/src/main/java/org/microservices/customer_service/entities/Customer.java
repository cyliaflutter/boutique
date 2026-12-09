// Définir le package
package org.microservices.customer_service.entities;

// --- Importations Jakarta Persistence (JPA) pour lier la classe à la base de données ---
import jakarta.persistence.Entity;          // Pour marquer la classe comme une table SQL
import jakarta.persistence.GeneratedValue;  // Pour générer automatiquement l'ID
import jakarta.persistence.GenerationType;  // Définit comment générer l'ID
import jakarta.persistence.Id;              // Définit la clé primaire de la table
import jakarta.persistence.Table;           // Définit le nom de la table en base de données

// --- Importations Jakarta Validation pour vérifier les données avant sauvegarde ---
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// --- Importations Lombok pour générer automatiquement le code de base : constructeur, getters, setters ... ---
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Indique que cette classe correspond à une entité en base de données
@Entity
// Spécifie le nom de la table dans la base de données
@Table(name = "customer")
// Génère automatiquement tous les getters, setters et méthodes utilitaires
@Data
// Génère un constructeur sans arguments (obligatoire)
@NoArgsConstructor
// Génère un constructeur qui contient tous les attributs
@AllArgsConstructor

public class Customer {

    @Id   // Annoter cet attribut comme la clé primaire de la table
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrémentation de l'ID(1, 2, 3...)
    private Long id;

    // Interdit que les valeurs des attributs soient vides ou nulles
    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    // Vérifie que la valeur est bien une adresse e-mail valide
    @Email
    private String email;

    @NotBlank
    private String phone;

    @NotBlank
    private String wilaya;

    @NotBlank
    private String city;

    // Age minimum
    @Min(10)
    // Age maximum
    @Max(100)
    private Integer age; // Champ optionnel

    // Constructeur pour créer un nouveau client (sans l'id généré généré automatiquement ni l'âge optionnel)
    public Customer(String firstName, String lastName, String email,
                    String phone, String wilaya, String city) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.wilaya = wilaya;
        this.city = city;
    }
}
