package com.example.demoApp.service;

import com.example.demoApp.model.Client;
import com.example.demoApp.model.ClientEntreprise;
import com.example.demoApp.model.Facture;
import com.example.demoApp.repository.ClientRepository;
import com.example.demoApp.repository.FactureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
@Transactional
public class GestionnaireFactures {

    private static final Logger log = LoggerFactory.getLogger(GestionnaireFactures.class);

    @Autowired
    private FactureRepository factureRepository;

    @Autowired
    private ClientRepository clientRepository;

    // ----------------- Factures -----------------
    public Facture ajouterFacture(Facture facture) {
        return factureRepository.save(facture);
    }

    public void supprimerFacture(Long id) {
        if (!factureRepository.existsById(id)) {
            throw new EntityNotFoundException("Facture introuvable pour id=" + id);
        }
        factureRepository.deleteById(id);
        log.debug("Facture supprimée id={}", id);
    }

    public Facture chercherFacture(Long id) {
        return factureRepository.findById(id).orElse(null);
    }

    public List<Facture> afficherToutesFactures() {
        return factureRepository.findAll();
    }

    // ----------------- Clients -----------------
    public Client ajouterClient(Client client) {
        return clientRepository.save(client);
    }

    public List<Client> afficherTousClients() {
        return clientRepository.findAll();
    }

    public void supprimerClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new EntityNotFoundException("Client introuvable pour id=" + id);
        }

        try {
            List<Facture> factures = factureRepository.findByClientId(id);
            if (factures != null && !factures.isEmpty()) {
                log.debug("Suppression de {} factures liées au client id={}", factures.size(), id);
                factureRepository.deleteAll(factures);
            }
            clientRepository.deleteById(id);
            log.debug("Client supprimé id={}", id);

        } catch (EmptyResultDataAccessException ex) {
            log.warn("Client déjà supprimé id={}", id);
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            log.error("Violation d'intégrité lors de la suppression du client id={}", id);
            throw ex;
        } catch (Exception ex) {
            log.error("Erreur inattendue lors de la suppression du client id={}", id, ex);
            throw ex;
        }
    }

    // ----------------- Filtrage -----------------
    /**
     * Filtre la liste des clients par montant minimum et fidélité minimum (uniquement pour entreprises)
     *
     * @param montantMin Montant minimum
     * @param fideliteMin Fidélité minimum (ne s'applique qu'aux entreprises)
     * @return Liste filtrée
     */
    public List<Client> filtrerClients(double montantMin, int fideliteMin) {
        // On récupère tous les clients
        List<Client> clients = clientRepository.findAll();

        // Utilisation de Map pour accéder plus facilement par id (optionnel si besoin)
        Map<String, Client> clientsMap = clients.stream()
                .collect(Collectors.toMap(Client::getIdClient, c -> c));

        // Filtrage
        return clients.stream()
                .filter(c -> c.getMontant() >= montantMin) // tous les clients
                .filter(c -> {
                    // filtrage fidélité uniquement pour entreprises
                    if ("Entreprise".equals(c.getTypeClient())) {
                        ClientEntreprise ce = (ClientEntreprise) c;
                        return ce.getFidelite() >= fideliteMin;
                    }
                    return true; // particuliers passent toujours
                })
                .collect(Collectors.toList());
    }
}
