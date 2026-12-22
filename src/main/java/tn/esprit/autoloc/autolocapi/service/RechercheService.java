package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.dto.*;
import tn.esprit.autoloc.autolocapi.mapper.*;
import tn.esprit.autoloc.autolocapi.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RechercheService implements IRechercheService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public List<ContratDTO> contratsParClient(String nom, String prenom) {
        if (nom.isBlank() || prenom.isBlank()) {
            throw new IllegalArgumentException("Nom et prénom obligatoires");
        }
        return contratRepository
                .findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
                        nom, prenom)
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<ReservationDTO> reservationsParClientEtVehicule(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin) {
        verifierDates(debut, fin);
        return reservationRepository
                .findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, debut, fin)
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<AgenceDTO> agencesParMontant(BigDecimal montant) {
        if (montant.signum() < 0) {
            throw new IllegalArgumentException("Le montant doit être positif ou nul");
        }
        return agenceRepository
                .findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toDto).toList();
    }

    @Override
    public List<VehiculeDTO> vehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate debut, LocalDate fin) {
        if (ville.isBlank() || !fin.isAfter(debut)) {
            throw new IllegalArgumentException(
                    "Ville obligatoire et date fin strictement supérieure au début");
        }
        return vehiculeRepository.rechercherDisponibles(
                ville, categorie, debut, fin, StatutVehicule.DISPONIBLE,
                List.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE))
                .stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    public List<ChiffreAffairesDTO> chiffreAffairesParAgence() {
        return agenceRepository.calculerChiffreAffairesParAgence();
    }

    @Override
    public List<ContratDTO> contratsEcheance(int heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être positif");
        }

        // Atelier 8 : dateFin est un LocalDate ; expiration à 00:00,
        // heure de Tunis (cohérent avec la clôture à 01:00).
        ZonedDateTime maintenant = ZonedDateTime.now(ZoneId.of("Africa/Tunis"));
        ZonedDateTime limite = maintenant.plusHours(heures);

        LocalDate premiereDate = maintenant.toLocalDate();
        if (!maintenant.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            premiereDate = premiereDate.plusDays(1);
        }
        LocalDate derniereDate = limite.toLocalDate();

        if (derniereDate.isBefore(premiereDate)) {
            return List.of();
        }
        return contratRepository.rechercherEcheances(premiereDate, derniereDate)
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<TopClientDTO> top5Clients() {
        return clientRepository.rechercherTopClients(PageRequest.of(0, 5));
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin précède le début");
        }
    }
}
