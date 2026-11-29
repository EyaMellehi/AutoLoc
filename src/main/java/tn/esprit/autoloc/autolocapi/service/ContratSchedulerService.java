package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    //@Scheduled(cron = "0 0 7 * * *", zone = "Africa/Tunis")
    @Scheduled(cron = "*/10 * * * * *")
    @Transactional(readOnly = true)
    public void verifierContratsEcheance() {

        LocalDate aujourdHui =
                LocalDate.now(ZoneId.of("Africa/Tunis"));

        LocalDate dateLimite = aujourdHui.plusDays(2);

        List<Contrat> contrats =
                contratRepository
                        .findByValideTrueAndReservation_DateFinBetween(
                                aujourdHui,
                                dateLimite
                        );

        log.info("Verification des contrats arrivant a echeance");

        for (Contrat contrat : contrats) {

            log.warn(
                    "Contrat {} arrive a echeance le {}",
                    contrat.getIdContrat(),
                    contrat.getReservation().getDateFin()
            );
        }

        log.info("Nombre de contrats concernes : {}", contrats.size());
    }
}