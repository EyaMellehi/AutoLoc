package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;

import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    Optional<Vehicule> findByImmatriculation(String immatriculation);


    // JPQL 1 : périodes semi-ouvertes [debut, fin).
    @Query("""
        SELECT v FROM Vehicule v
        WHERE LOWER(v.agence.ville) = LOWER(:ville)
          AND v.categorie = :categorie
          AND v.statut = :statutDisponible
          AND NOT EXISTS (
              SELECT r.idReservation FROM Reservation r
              WHERE r.vehicule = v
                AND r.statut IN :statutsBloquants
                AND r.dateDebut < :fin
                AND r.dateFin > :debut
          )
        ORDER BY v.idVehicule ASC
        """)
    List<Vehicule> rechercherDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin,
            @Param("statutDisponible") StatutVehicule statutDisponible,
            @Param("statutsBloquants") List<StatutReservation> statutsBloquants);
}
