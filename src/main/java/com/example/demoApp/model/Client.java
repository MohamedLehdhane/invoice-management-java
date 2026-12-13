// Déclaration du package de la classe
package com.example.demoApp.model;

// Importation des annotations JPA pour la persistance
import jakarta.persistence.*;

// Annotation JPA indiquant que cette classe est une entité persistante
@Entity
// Définition de la stratégie d'héritage JOINED pour les classes qui héritent de Client
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Client {

    // Clé primaire de la table Client, générée automatiquement
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifiant unique du client, obligatoire
    @Column(unique = true, nullable = false)
    protected String idClient;

    // Nom du client, obligatoire
    @Column(nullable = false)
    protected String nom;

    // Montant associé au client (ex : total des factures)
    protected double montant;

    // Constructeur par défaut nécessaire pour JPA
    public Client() {}

    // Constructeur paramétré pour initialiser un client
    public Client(String idClient, String nom, double montant) {
        this.idClient = idClient;
        this.nom = nom;
        this.montant = montant;
    }

    // Méthode abstraite pour calculer la remise selon le type de client
    public abstract double calculerRemise(double montant);

    // Méthode pour déterminer le type du client (Entreprise ou Particulier)
    public String getTypeClient() {
        if (this instanceof ClientEntreprise) {
            return "Entreprise";
        } else if (this instanceof ClientParticulier) {
            return "Particulier";
        }
        return "Inconnu";
    }

    // Getters et Setters pour accéder et modifier les attributs

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdClient() { return idClient; }
    public void setIdClient(String idClient) { this.idClient = idClient; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
}
