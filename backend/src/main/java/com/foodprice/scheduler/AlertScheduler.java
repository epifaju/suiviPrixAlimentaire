// ============================================================
// Fichier : backend/src/main/java/com/foodprice/scheduler/AlertScheduler.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.scheduler;

import com.foodprice.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertScheduler {

    private final AlertService alertService;

    @Scheduled(cron = "0 0 * * * *")
    public void processHourlyAlerts() {
        log.debug("Running hourly alert processing");
        alertService.processAlerts(LocalDate.now());
    }
}
