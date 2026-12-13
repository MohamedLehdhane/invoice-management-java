// Déclaration du package de la classe
package com.example.demoApp.model;

// Importation des annotations JPA et des classes Java nécessaires
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Annotation JPA indiquant que cette classe représente une table dans la base de données
@Entity
public class Facture {

    // Clé primaire de la table Facture, générée automatiquement
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relation Many-to-One avec la classe Client
    // Chaque facture est liée à un seul client
    @ManyToOne
    @JoinColumn(name = "client_id") // Nom de la colonne dans la table Facture
    private Client client;

    // Relation One-to-Many avec PosteFacturable
    // Une facture peut contenir plusieurs postes facturables
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PosteFacturable> postes = new ArrayList<>();

    // Date de création de la facture
    private LocalDate dateFacture;

    // Constructeur par défaut : initialise la date au jour courant
    public Facture() {
        this.dateFacture = LocalDate.now();
    }

    // Constructeur avec un client : initialise la facture pour ce client et la date
    public Facture(Client client) {
        this.client = client;
        this.dateFacture = LocalDate.now();
    }

    // Méthode pour ajouter un poste facturable à la facture
    public void ajouterPoste(PosteFacturable poste) {
        postes.add(poste);
    }

    // Calcul du total Hors Taxes (HT) en sommant le total de chaque poste
    public double calculerTotalHT() {
        return postes.stream().mapToDouble(PosteFacturable::calculerTotal).sum();
    }

    // Calcul du total TTC en appliquant la remise éventuelle du client
    public double calculerTotalTTC() {
        double totalHT = calculerTotalHT();
        double remise = client.calculerRemise(totalHT);
        return totalHT - remise;
    }

    // Récupération du montant de la remise appliquée sur la facture
    public double getMontantRemise() {
        double totalHT = calculerTotalHT();
        return client.calculerRemise(totalHT);
    }

    // Récupération du pourcentage de remise si le client est une entreprise
    public String getPourcentageRemise() {
        if (client instanceof ClientEntreprise) {
            return ((ClientEntreprise) client).getRemisePourcentage();
        }
        return "0%"; // Pour un client particulier, pas de remise
    }

    // Getters et Setters pour les attributs de la classe

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public List<PosteFacturable> getPostes() { return postes; }
    public void setPostes(List<PosteFacturable> postes) { this.postes = postes; }

    public LocalDate getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDate dateFacture) { this.dateFacture = dateFacture; }
}
