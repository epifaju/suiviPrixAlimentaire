// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/AuthException.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Exception métier authentification
// ============================================================
package com.foodprice.exception;

public class AuthException extends RuntimeException {

    private final String code;

    public AuthException(String message) {
        this(message, "AUTH_ERROR");
    }

    public AuthException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
