// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/UnprocessableValidationException.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Erreur métier de validation (422)
// ============================================================
package com.foodprice.exception;

public class UnprocessableValidationException extends RuntimeException {

    private final String code;

    public UnprocessableValidationException(String message) {
        this(message, "UNPROCESSABLE_VALIDATION");
    }

    public UnprocessableValidationException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
