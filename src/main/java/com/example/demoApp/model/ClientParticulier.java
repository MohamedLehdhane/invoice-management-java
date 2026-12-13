// Déclaration du package dans lequel se trouve cette classe
package com.example.demoApp.model;

// Importation de l'annotation @Entity de JPA pour indiquer que cette classe est une entité persistante
import jakarta.persistence.Entity;

// Annotation JPA indiquant que cette classe représente une table dans la base de données
@Entity
// Définition de la classe ClientParticulier qui hérite de la classe abstraite Client
public class ClientParticulier extends Client {

    // Constructeur par défaut (sans paramètres) nécessaire pour JPA
    public ClientParticulier() {}

    // Constructeur paramétré pour initialiser un client particulier avec id, nom et montant
    public ClientParticulier(String idClient, String nom, double montant) {
        // Appel du constructeur de la classe parente Client
        super(idClient, nom, montant);
    }

    // Redéfinition de la méthode abstraite calculerRemise héritée de Client
    @Override
    public double calculerRemise(double montant) {
        // Pour un client particulier, aucune remise n'est appliquée (0%)
        return 0;
    }

}
