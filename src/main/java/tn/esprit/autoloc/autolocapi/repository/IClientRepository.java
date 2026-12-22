package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.autolocapi.dto.TopClientDTO;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Client;

import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByNomAndPrenom(String nom, String prenom);


    // JPQL 4
    @Query("""
        SELECT new tn.esprit.autoloc.autolocapi.dto.TopClientDTO(
            c.idClient, c.nom, c.prenom, COUNT(r))
        FROM Client c JOIN c.reservations r
        GROUP BY c.idClient, c.nom, c.prenom
        ORDER BY COUNT(r) DESC, c.idClient ASC
        """)
    List<TopClientDTO> rechercherTopClients(Pageable pageable);
}
