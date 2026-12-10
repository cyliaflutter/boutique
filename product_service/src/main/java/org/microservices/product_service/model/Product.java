
/* package org.microservices.product_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String author;
    private int volume;
    private String genre;
    private double price;
    private int stock;

    public Product() { }

    public Product(String title, String author, int volume,
                   String genre, double price, int stock) {
        this.title = title;
        this.author = author;
        this.volume = volume;
        this.genre = genre;
        this.price = price;
        this.stock = stock;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}

 */

// Deux bibliothèques sont utilisées :
// jakarta.persistence pour fournir les annotations JPA nécessaires à la persistance des données.
// Lombok pour simplifier le code en générant automatiquement certaines méthodes Java.

package org.microservices.product_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity // Cette annotation indique à Hibernate que cette classe est une entité persistante.
@Getter // Avec cette annotation, Lombok crée automatiquement une méthode getter pour chaque attribut.
@Setter // Avec cette annotation, Lombok crée automatiquement les setters pour chaque attribut.
@NoArgsConstructor // Cette annotation génère un constructeur sans paramètres.
@AllArgsConstructor // Cette annotation génère un constructeur avec tous les attributs de la classe.
public class Product {

    @Id // Cette annotation indique que l'attribut id est la clé primaire.
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Définit la stratégie de génération automatique de la clé primaire.
    private Long id;

    @NotBlank
    private String title;

    @NotBlank
    private String author;

    @Min(1)
    private int volume;

    @NotBlank
    private String genre;

    @PositiveOrZero
    private double price;

    @PositiveOrZero
    private int stock;
}