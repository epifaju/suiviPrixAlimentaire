// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/InvalidTokenException.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Token JWT ou refresh invalide
// ============================================================
package com.foodprice.exception;

public class InvalidTokenException extends AuthException {

    public InvalidTokenException(String message) {
        super(message, "INVALID_TOKEN");
    }
}
