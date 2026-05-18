// ============================================================
// Fichier : backend/src/main/java/com/foodprice/aspect/ValidationAlertAspect.java
// Étape   : 9 – Panier & alertes — déclenchement après validation
// ============================================================
package com.foodprice.aspect;

import com.foodprice.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Aspect
@Component
@RequiredArgsConstructor
public class ValidationAlertAspect {

    private final AlertService alertService;

    @AfterReturning(
            pointcut = "execution(* com.foodprice.service.PriceEntryService.validateEntry(..))"
    )
    public void afterValidation() {
        alertService.processAlerts(LocalDate.now());
    }
}
