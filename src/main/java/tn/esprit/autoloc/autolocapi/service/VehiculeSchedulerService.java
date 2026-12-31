package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;

import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Scheduled(cron = "*/10 * * * * *", zone = "Africa/Tunis")
    @Transactional
    public void terminerLocations() {

        log.info("=== Début de vérification des locations ===");
        LocalDate aujourdHui =
                LocalDate.now(ZoneId.of("Africa/Tunis"));

        List<Reservation> reservations =
                reservationRepository
                        .findByStatutAndDateFinLessThanEqual(
                                StatutReservation.CONFIRMEE,
                                aujourdHui
                        );

        log.info("Nombre de réservations à terminer : {}",
                reservations.size());
        for (Reservation reservation : reservations) {

            // Terminer la reservation
            reservation.setStatut(
                    StatutReservation.TERMINEE
            );

            reservationRepository.save(reservation);

            // Recuperer le vehicule
            Vehicule vehicule = reservation.getVehicule();

            if (vehicule != null
                    && vehicule.getStatut() == StatutVehicule.LOUE) {

                boolean locationEnCours =
                        reservationRepository
                                .existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThan(
                                        vehicule.getIdVehicule(),
                                        StatutReservation.CONFIRMEE,
                                        aujourdHui,
                                        aujourdHui
                                );

                if (!locationEnCours) {

                    vehicule.setStatut(
                            StatutVehicule.DISPONIBLE
                    );

                    vehiculeRepository.save(vehicule);

                    log.info(
                            "Vehicule {} disponible",
                            vehicule.getImmatriculation()
                    );
                }
            }

            log.info(
                    "Reservation {} terminee",
                    reservation.getIdReservation()
            );
        }
    }
}