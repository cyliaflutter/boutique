package org.microservices.customer_service; // Définir le package

// Importation des dépendances Spring Boot
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Annotation pour déclarer que cette classe est le point d'entrée de l'application Spring Boot
@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        // Démarrer le service
        SpringApplication.run(CustomerServiceApplication.class, args);
        // Afficher un message pour confirmer le démarrage
        System.out.println("Customer Service is running...");
    }
}

