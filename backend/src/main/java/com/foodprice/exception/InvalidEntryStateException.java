// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/InvalidEntryStateException.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Transition de workflow invalide (409)
// ============================================================
package com.foodprice.exception;

public class InvalidEntryStateException extends RuntimeException {

    private final String code;

    public InvalidEntryStateException(String message) {
        this(message, "INVALID_ENTRY_STATE");
    }

    public InvalidEntryStateException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
