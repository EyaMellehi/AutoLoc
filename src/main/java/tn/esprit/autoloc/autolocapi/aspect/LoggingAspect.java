package tn.esprit.autoloc.autolocapi.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("execution(public * tn.esprit.autoloc.autolocapi.service..*(..))")
    public void methodesService() {
    }

    @Before("methodesService()")
    public void avant(JoinPoint jp) {
        log.info("[BEFORE] {}", jp.getSignature().toShortString());
    }

    @After("methodesService()")
    public void apres(JoinPoint jp) {
        log.info("[AFTER] {}", jp.getSignature().toShortString());
    }

    @AfterReturning("methodesService()")
    public void apresSucces(JoinPoint jp) {
        log.info("[AFTER RETURNING] {} : succès", jp.getSignature().toShortString());
    }

    @AfterThrowing(pointcut = "methodesService()", throwing = "ex")
    public void apresErreur(JoinPoint jp, Throwable ex) {
        log.warn("[AFTER THROWING] {} : {}",
                jp.getSignature().toShortString(), ex.getClass().getSimpleName());
    }

    @Around("methodesService()")
    public Object mesurerTemps(ProceedingJoinPoint jp) throws Throwable {
        long debut = System.nanoTime();
        log.info("[AROUND - début] {}", jp.getSignature().toShortString());
        try {
            return jp.proceed();
        } finally {
            long duree = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - debut);
            log.info("[AROUND - fin] {} : {} ms",
                    jp.getSignature().toShortString(), duree);
        }
    }
}
