// Package contenant les classes du modèle (couche Model du MVC)
package com.example.demoApp.model;

import jakarta.persistence.Entity;

// Annotation JPA indiquant que cette classe est une entité persistée en base de données
@Entity
public class ClientEntreprise extends Client {

    // Attribut représentant le nombre d'années de fidélité du client
    private int fidelite;

    // Constructeur par défaut requis par JPA
    public ClientEntreprise() {}

    // Constructeur avec paramètres permettant d'initialiser l'objet ClientEntreprise
    public ClientEntreprise(String idClient, String nom, double montant, int fidelite) {
        // Appel du constructeur de la classe mère Client
        super(idClient, nom, montant);
        this.fidelite = fidelite;
    }

    // Redéfinition de la méthode de la classe Client
    // Cette méthode calcule la remise selon la fidélité du client entreprise
    @Override
    public double calculerRemise(double montant) {
        if (fidelite >= 5) {
            return montant * 0.10; // Remise de 10% si fidélité >= 5 ans
        } else if (fidelite >= 2) {
            return montant * 0.05; // Remise de 5% si fidélité entre 2 et 4 ans
        }
        return 0; // Aucune remise si fidélité < 2 ans
    }

    // Getter pour récupérer la fidélité du client
    public int getFidelite() {
        return fidelite;
    }

    // Setter pour modifier la fidélité du client
    public void setFidelite(int fidelite) {
        this.fidelite = fidelite;
    }

    // Méthode utilitaire permettant d'afficher le pourcentage de remise sous forme de texte
    public String getRemisePourcentage() {
        if (fidelite >= 5) return "10%";
        if (fidelite >= 2) return "5%";
        return "0%";
    }
}
