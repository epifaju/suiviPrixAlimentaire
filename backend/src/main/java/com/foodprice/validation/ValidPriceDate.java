// ============================================================
// Fichier : backend/src/main/java/com/foodprice/validation/ValidPriceDate.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Contrainte de validation sur priceDate
// ============================================================
package com.foodprice.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = PriceDateValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPriceDate {

    String message() default "priceDate must not be in the future and must be within the last 3 days";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
