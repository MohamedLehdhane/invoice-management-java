// Déclaration du package de la classe
package com.example.demoApp.model;

// Importation des annotations JPA pour la persistance
import jakarta.persistence.*;

// Annotation JPA indiquant que cette classe est une entité persistante
@Entity
public class PosteFacturable {

    // Clé primaire de la table, générée automatiquement
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Description du poste facturable (ex : "Veste blanche")
    private String description;

    // Prix unitaire de l'article ou service
    private double prixUnitaire;

    // Quantité commandée
    private int quantite;

    // Constructeur par défaut nécessaire pour JPA
    public PosteFacturable() {}

    // Constructeur paramétré pour initialiser un poste facturable avec ses attributs
    public PosteFacturable(String description, double prixUnitaire, int quantite) {
        this.description = description;
        this.prixUnitaire = prixUnitaire;
        this.quantite = quantite;
    }

    // Méthode pour calculer le total du poste : prix unitaire * quantité
    public double calculerTotal() {
        return prixUnitaire * quantite;
    }

    // Getters et Setters pour accéder et modifier les attributs

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
}
