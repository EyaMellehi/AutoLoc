package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.autolocapi.dto.ChiffreAffairesDTO;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Agence;
public interface IAgenceRepository extends JpaRepository<Agence, Long>{


    // Keyword 3
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
            BigDecimal montant);

    // JPQL 2 : agences sans contrat incluses.
    @Query("""
        SELECT new tn.esprit.autoloc.autolocapi.dto.ChiffreAffairesDTO(
            a.idAgence, a.nom, SUM(c.montantTotal))
        FROM Agence a
        LEFT JOIN a.vehicules v
        LEFT JOIN v.reservations r
        LEFT JOIN r.contrat c
        GROUP BY a.idAgence, a.nom
        ORDER BY COALESCE(SUM(c.montantTotal), 0) DESC, a.idAgence ASC
        """)
    List<ChiffreAffairesDTO> calculerChiffreAffairesParAgence();
}
