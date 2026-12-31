package tn.esprit.autoloc.autolocapi.web.controller;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import jakarta.annotation.PreDestroy;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.service.ContratSchedulerService;
import tn.esprit.autoloc.autolocapi.service.VehiculeSchedulerService;
import java.time.*;
import java.util.*;

@RestController
@Profile("demo")
@RequestMapping("/demo")
public class DemoController {
    private final ContratSchedulerService contrats;
    private final VehiculeSchedulerService vehicules;
    private final Logger logger = (Logger) LoggerFactory.getLogger("tn.esprit.autoloc");
    private final Deque<String> lignes = new ArrayDeque<>();
    private final AppenderBase<ILoggingEvent> journal = new AppenderBase<>() {
        @Override
        protected void append(ILoggingEvent event) {
            String source = event.getLoggerName();
            if (!source.endsWith("LoggingAspect") && !source.endsWith("SchedulerService")) return;
            synchronized (lignes) {
                if (lignes.size() == 180) lignes.removeFirst();
                lignes.addLast(Instant.ofEpochMilli(event.getTimeStamp())
                        .atZone(ZoneId.of("Africa/Tunis")).toLocalTime() + " "
                        + event.getLevel() + " " + event.getFormattedMessage());
            }
        }
    };

    public DemoController(ContratSchedulerService contrats, VehiculeSchedulerService vehicules) {
        this.contrats = contrats;
        this.vehicules = vehicules;
        journal.start();
        logger.addAppender(journal);
    }

    @PreDestroy
    void fermer() {
        logger.detachAppender(journal);
        journal.stop();
    }

    @GetMapping("/logs")
    public List<String> logs() {
        synchronized (lignes) {
            return List.copyOf(lignes);
        }
    }

    @PostMapping("/schedulers")
    public Map<String, Instant> executer() {
        contrats.verifierContratsEcheance();
        vehicules.terminerLocations();
        return Map.of("fin", Instant.now());
    }
}
