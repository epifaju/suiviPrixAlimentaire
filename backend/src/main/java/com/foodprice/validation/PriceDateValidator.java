// ============================================================
// Fichier : backend/src/main/java/com/foodprice/validation/PriceDateValidator.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : priceDate non future, max 3 jours dans le passé
// ============================================================
package com.foodprice.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class PriceDateValidator implements ConstraintValidator<ValidPriceDate, LocalDate> {

    @Override
    public boolean isValid(LocalDate priceDate, ConstraintValidatorContext context) {
        if (priceDate == null) {
            return true;
        }
        LocalDate today = LocalDate.now();
        LocalDate oldestAllowed = today.minusDays(3);
        return !priceDate.isAfter(today) && !priceDate.isBefore(oldestAllowed);
    }
}
