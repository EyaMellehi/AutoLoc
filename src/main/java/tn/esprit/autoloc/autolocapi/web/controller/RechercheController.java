package tn.esprit.autoloc.autolocapi.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.dto.*;
import tn.esprit.autoloc.autolocapi.service.IRechercheService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/recherches")
@RequiredArgsConstructor
@Tag(name = "Atelier 9 - Recherches")
public class RechercheController {

    private final IRechercheService rechercheService;

    @GetMapping("/contrats/client")
    @Operation(summary = "Keyword 1 - Contrats par nom et prénom du client")
    public List<ContratDTO> contratsParClient(
            @RequestParam("nom") String nom, @RequestParam("prenom") String prenom) {
        return rechercheService.contratsParClient(nom, prenom);
    }

    @GetMapping("/reservations")
    @Operation(summary = "Keyword 2 - Réservations par client, véhicule et dates")
    public List<ReservationDTO> reservationsParClientEtVehicule(
            @RequestParam("idClient") Long idClient,
            @RequestParam("idVehicule") Long idVehicule,
            @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return rechercheService.reservationsParClientEtVehicule(idClient, idVehicule, debut, fin);
    }

    @GetMapping("/agences/montant")
    @Operation(summary = "Keyword 3 - Agences avec un contrat supérieur au montant")
    public List<AgenceDTO> agencesParMontant(@RequestParam("montant") BigDecimal montant) {
        return rechercheService.agencesParMontant(montant);
    }

    @GetMapping("/vehicules/disponibles")
    @Operation(summary = "JPQL 1 - Véhicules disponibles sans chevauchement")
    public List<VehiculeDTO> vehiculesDisponibles(
            @RequestParam("ville") String ville,
            @RequestParam("categorie") CategorieVehicule categorie,
            @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return rechercheService.vehiculesDisponibles(ville, categorie, debut, fin);
    }

    @GetMapping("/agences/chiffre-affaires")
    @Operation(summary = "JPQL 2 - Somme des montants des contrats par agence")
    public List<ChiffreAffairesDTO> chiffreAffairesParAgence() {
        return rechercheService.chiffreAffairesParAgence();
    }

    @GetMapping("/contrats/echeance")
    @Operation(summary = "JPQL 3 - Contrats valides arrivant à échéance sous N heures")
    public List<ContratDTO> contratsEcheance(@RequestParam("heures") int heures) {
        return rechercheService.contratsEcheance(heures);
    }

    @GetMapping("/clients/top5")
    @Operation(summary = "JPQL 4 - Top 5 des clients par nombre de réservations")
    public List<TopClientDTO> top5Clients() {
        return rechercheService.top5Clients();
    }
}
