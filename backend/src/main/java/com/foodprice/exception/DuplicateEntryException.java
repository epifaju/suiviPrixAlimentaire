// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/DuplicateEntryException.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Doublon de saisie détecté (409)
// ============================================================
package com.foodprice.exception;

public class DuplicateEntryException extends RuntimeException {

    private final String code;

    public DuplicateEntryException(String message) {
        this(message, "DUPLICATE_ENTRY");
    }

    public DuplicateEntryException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
