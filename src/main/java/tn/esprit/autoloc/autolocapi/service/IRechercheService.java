package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.dto.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IRechercheService {
    List<ContratDTO> contratsParClient(String nom, String prenom);
    List<ReservationDTO> reservationsParClientEtVehicule(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin);
    List<AgenceDTO> agencesParMontant(BigDecimal montant);
    List<VehiculeDTO> vehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate debut, LocalDate fin);
    List<ChiffreAffairesDTO> chiffreAffairesParAgence();
    List<ContratDTO> contratsEcheance(int heures);
    List<TopClientDTO> top5Clients();
}
