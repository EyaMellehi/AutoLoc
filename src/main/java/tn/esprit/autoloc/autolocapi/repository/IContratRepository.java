package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Contrat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IContratRepository
        extends JpaRepository<Contrat, Long> {

    Optional<Contrat> findByDateSignature(
            LocalDate dateSignature
    );

    List<Contrat> findByValideTrueAndReservation_DateFinBetween(
            LocalDate dateDebut,
            LocalDate dateFin
    );


    // Keyword 1
    List<Contrat> findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
            String nom, String prenom);

    // JPQL 3 : la date de fin appartient à la réservation.
    @Query("""
        SELECT c FROM Contrat c
        WHERE c.valide = true
          AND c.reservation.dateFin BETWEEN :premiereDate AND :derniereDate
        ORDER BY c.reservation.dateFin ASC
        """)
    List<Contrat> rechercherEcheances(
            @Param("premiereDate") LocalDate premiereDate,
            @Param("derniereDate") LocalDate derniereDate);
}
