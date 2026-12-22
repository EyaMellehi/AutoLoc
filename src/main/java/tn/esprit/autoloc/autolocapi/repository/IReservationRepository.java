package tn.esprit.autoloc.autolocapi.repository;



import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository
        extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByDateDebutAndDateFin(
            LocalDate dateDebut,
            LocalDate dateFin
    );

    List<Reservation> findByStatutAndDateFinLessThanEqual(
            StatutReservation statut,
            LocalDate dateFin
    );

    boolean existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThan(
            Long idVehicule,
            StatutReservation statut,
            LocalDate dateDebut,
            LocalDate dateFin
    );


    // Keyword 2
    List<Reservation> findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin);
}
