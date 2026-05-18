// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/BasketAccessDeniedException.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class BasketAccessDeniedException extends RuntimeException {

    public BasketAccessDeniedException(String message) {
        super(message);
    }
}
