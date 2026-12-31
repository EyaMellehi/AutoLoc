package tn.esprit.autoloc.autolocapi.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.autoloc.autolocapi.dto.*;
import tn.esprit.autoloc.autolocapi.service.IAffectationService;
import java.time.LocalDate;

@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
public class AffectationController {

    private final IAffectationService service;

    @PutMapping("/reservation-client")
    public ReservationResponseDTO affecterClient(
            @RequestParam Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {

        return service.affecterReservationAClient(
                idReservation, nom, prenom);
    }

    @PutMapping("/vehicule-equipement")
    public VehiculeDTO affecterEquipement(
            @RequestParam Long idVehicule,
            @RequestParam Long idEquipement) {

        return service.affecterVehiculeAEquipement(
                idVehicule, idEquipement);
    }

    @PutMapping("/maintenance-vehicule")
    public VehiculeDTO affecterMaintenance(
            @RequestParam String description,
            @RequestParam String immatriculation) {

        return service.affecterMaintenanceAvehicule(
                description, immatriculation);
    }

    @PutMapping("/contrat-reservation")
    public ContratDTO affecterContrat(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateSignature,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin) {

        return service.affecterContratAReservation(
                dateSignature, dateDebut, dateFin);
    }

    @PostMapping("/reservation-contrat")
    public ReservationResponseDTO creer(
            @Valid @RequestBody
            ReservationWithContratRequestDTO dto) {

        return service.creerReservationEtContratAssocie(dto);
    }
}