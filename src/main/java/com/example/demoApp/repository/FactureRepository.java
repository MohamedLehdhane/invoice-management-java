package com.example.demoApp.repository;

import com.example.demoApp.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FactureRepository extends JpaRepository<Facture, Long> {
    /**
     * Retourne toutes les factures liées au client d'id fourni.
     * Spring Data génèrera automatiquement la requête basée sur le nom de la méthode
     * si la propriété dans Facture s'appelle "client" et que Client a une propriété "id".
     */
    List<Facture> findByClientId(Long clientId);
}