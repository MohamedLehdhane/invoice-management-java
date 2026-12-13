package com.example.demoApp.controller;

// Import des classes du modèle
import com.example.demoApp.model.Client;
import com.example.demoApp.model.ClientEntreprise;
import com.example.demoApp.model.ClientParticulier;
import com.example.demoApp.model.Facture;
import com.example.demoApp.model.PosteFacturable;

// Import des services
import com.example.demoApp.service.GestionnaireFactures;
import com.example.demoApp.service.PdfService;

// Import Spring
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur principal de l'application.
 * Il gère les requêtes HTTP, l'interaction avec les services
 * et l'affichage des données dans l'interface utilisateur.
 */
@Controller
public class ControllerApp {

    // Injection du service de gestion des clients et factures
    @Autowired
    private GestionnaireFactures gestionnaire;

    // Service responsable de la génération des factures en PDF
    @Autowired
    private PdfService pdfService;

    /**
     * Page principale de l'application
     * Gère l'affichage des clients et factures avec filtres optionnels
     */
    @GetMapping("/")
    public String index(
            @RequestParam(required = false) String searchClient,  // Filtre par nom
            @RequestParam(required = false) Double montantMin,    // Filtre par montant minimum
            @RequestParam(required = false) Integer fideliteMin,  // Filtre fidélité (entreprises)
            Model model) {

        // Récupération de tous les clients
        List<Client> clientsList = gestionnaire.afficherTousClients();
        if (clientsList == null) clientsList = new ArrayList<>();

        // Conversion de la liste en Map pour faciliter le filtrage
        Map<String, Client> clientsMap = clientsList.stream()
                .collect(Collectors.toMap(Client::getIdClient, c -> c));

        // Filtrage par nom (si fourni)
        if (searchClient != null && !searchClient.isEmpty()) {
            String lowerSearch = searchClient.toLowerCase();
            clientsMap = clientsMap.entrySet().stream()
                    .filter(e -> e.getValue().getNom().toLowerCase().contains(lowerSearch))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        // Filtrage par montant minimum (applicable à tous les clients)
        if (montantMin != null) {
            clientsMap = clientsMap.entrySet().stream()
                    .filter(e -> e.getValue().getMontant() >= montantMin)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        // Filtrage par fidélité minimum (applicable uniquement aux clients entreprises)
        if (fideliteMin != null) {
            clientsMap = clientsMap.entrySet().stream()
                    .filter(e -> e.getValue() instanceof ClientEntreprise)
                    .filter(e -> ((ClientEntreprise) e.getValue()).getFidelite() >= fideliteMin)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        // Liste finale des clients filtrés
        List<Client> clientsFiltres = new ArrayList<>(clientsMap.values());

        // Récupération de toutes les factures
        List<Facture> facturesList = gestionnaire.afficherToutesFactures();
        if (facturesList == null) facturesList = new ArrayList<>();

        // Filtrage des factures pour ne garder que celles des clients filtrés
        Set<String> clientIdsFiltres = clientsFiltres.stream()
                .map(Client::getIdClient)
                .collect(Collectors.toSet());

        List<Facture> facturesFiltres = facturesList.stream()
                .filter(f -> clientIdsFiltres.contains(f.getClient().getIdClient()))
                .collect(Collectors.toList());

        // Passage des listes et filtres à la vue
        model.addAttribute("clients", clientsFiltres);
        model.addAttribute("factures", facturesFiltres);
        model.addAttribute("searchClient", searchClient);
        model.addAttribute("montantMin", montantMin);
        model.addAttribute("fideliteMin", fideliteMin);

        // Définir l'onglet actif par défaut
        if (!model.containsAttribute("activeTab")) {
            model.addAttribute("activeTab", "clients");
        }
        return "index";
    }

    /**
     * Ajout d'un client particulier
     */
    @PostMapping("/client/particulier")
    public String ajouterClientParticulier(
            @RequestParam String nom,
            @RequestParam double montant,
            RedirectAttributes redirectAttributes) {

        // Génération automatique de l'identifiant client
        String idClient = generateClientId("C");

        // Création du client particulier
        Client client = new ClientParticulier(idClient, nom, montant);

        // Enregistrement du client via le service
        gestionnaire.ajouterClient(client);

        // Message de confirmation pour l'utilisateur
        redirectAttributes.addFlashAttribute(
                "message", "Client particulier ajouté avec ID: " + idClient);
        redirectAttributes.addFlashAttribute("activeTab", "clients");

        return "redirect:/";
    }

    /**
     * Ajout d'un client entreprise
     */
    @PostMapping("/client/entreprise")
    public String ajouterClientEntreprise(
            @RequestParam String nom,
            @RequestParam double montant,
            @RequestParam int fidelite,
            RedirectAttributes redirectAttributes) {

        // Génération automatique de l'identifiant client
        String idClient = generateClientId("E");

        // Création du client entreprise avec fidélité
        Client client = new ClientEntreprise(idClient, nom, montant, fidelite);

        // Enregistrement du client via le service
        gestionnaire.ajouterClient(client);

        // Message de confirmation pour l'utilisateur
        redirectAttributes.addFlashAttribute(
                "message", "Client entreprise ajouté avec ID: " + idClient);
        redirectAttributes.addFlashAttribute("activeTab", "clients");

        return "redirect:/";
    }

    /**
     * Génère un identifiant client unique
     * Préfixe "C" pour particulier et "E" pour entreprise
     */
    private String generateClientId(String prefix) {

        List<Client> clients = gestionnaire.afficherTousClients();
        int maxNumber = 0;

        // Recherche du plus grand numéro existant pour éviter les doublons
        for (Client c : clients) {
            String id = c.getIdClient();
            if (id != null && id.startsWith(prefix)) {
                try {
                    int number = Integer.parseInt(id.substring(1));
                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException e) {
                    // Ignorer les identifiants invalides
                }
            }
        }

        // Génération du nouvel identifiant
        return String.format("%s%03d", prefix, maxNumber + 1);
    }

    /**
     * Création d'une facture pour un client donné
     */
    @PostMapping("/facture/create")
    public String creerFacture(@RequestParam Long clientId,
                               RedirectAttributes redirectAttributes) {

        // Recherche du client correspondant
        Client client = gestionnaire.afficherTousClients()
                .stream()
                .filter(c -> c.getId().equals(clientId))
                .findFirst()
                .orElse(null);

        if (client != null) {
            // Création d'une nouvelle facture
            Facture facture = new Facture(client);

            // Ajout d'un poste facturable par défaut
            facture.ajouterPoste(
                    new PosteFacturable("Facturation principale",
                            client.getMontant(), 1));

            // Enregistrement de la facture via le service
            gestionnaire.ajouterFacture(facture);

            redirectAttributes.addFlashAttribute("message", "Facture créée.");
            redirectAttributes.addFlashAttribute("activeTab", "factures");
        } else {
            // Gestion du cas où le client n'existe pas
            redirectAttributes.addFlashAttribute(
                    "error", "Client introuvable pour créer la facture.");
            redirectAttributes.addFlashAttribute("activeTab", "clients");
        }

        return "redirect:/";
    }

    /**
     * Exportation d'une facture au format PDF
     */
    @GetMapping("/facture/pdf/{id}")
    public ResponseEntity<byte[]> exporterFacturePdf(@PathVariable Long id) {

        try {
            // Recherche de la facture
            Facture facture = gestionnaire.chercherFacture(id);
            if (facture == null) {
                return ResponseEntity.notFound().build();
            }

            // Génération du PDF
            byte[] pdfBytes = pdfService.generateInvoicePdf(facture);

            // Configuration des headers HTTP pour le téléchargement
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData(
                    "attachment", "facture_" + id + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Suppression d'un client
     */
    @PostMapping("/client/delete/{id}")
    public String supprimerClient(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        try {
            gestionnaire.supprimerClient(id);
            redirectAttributes.addFlashAttribute(
                    "message", "Client supprimé avec succès.");
        } catch (EmptyResultDataAccessException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "Client introuvable.");
        }
        return "redirect:/";
    }

    /**
     * Suppression d'une facture
     */
    @PostMapping("/facture/delete/{id}")
    public String supprimerFacture(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        try {
            gestionnaire.supprimerFacture(id);
            redirectAttributes.addFlashAttribute(
                    "message", "Facture supprimée avec succès.");
        } catch (EmptyResultDataAccessException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "Facture introuvable.");
        }
        redirectAttributes.addFlashAttribute("activeTab", "factures");
        return "redirect:/";
    }

    /**
     * Endpoint pour récupérer un client par son ID (REST)
     */
    @GetMapping("/client/{id}")
    @ResponseBody
    public Client getClient(@PathVariable String id) {
        return gestionnaire.afficherTousClients()
                .stream()
                .filter(c -> c.getIdClient().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Endpoint pour modifier un client
     */
    @PostMapping("/client/update")
    public String updateClient(
            @RequestParam String idClient,
            @RequestParam String nom,
            @RequestParam double montant,
            @RequestParam(required = false) Integer fidelite,
            RedirectAttributes redirectAttributes) {

        Client client = gestionnaire.afficherTousClients()
                .stream()
                .filter(c -> c.getIdClient().equals(idClient))
                .findFirst()
                .orElse(null);

        if(client != null) {
            // Mise à jour des informations générales
            client.setNom(nom);
            client.setMontant(montant);

            // Mise à jour de la fidélité pour les entreprises
            if(client instanceof ClientEntreprise && fidelite != null) {
                ((ClientEntreprise) client).setFidelite(fidelite);
            }

            // Enregistrement de la modification
            gestionnaire.ajouterClient(client); // Ici, la méthode updateClient devrait idéalement être utilisée
            redirectAttributes.addFlashAttribute("message", "Client modifié avec succès.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Client introuvable.");
        }

        redirectAttributes.addFlashAttribute("activeTab", "clients");
        return "redirect:/";
    }

}
