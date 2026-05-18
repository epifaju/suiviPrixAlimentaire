// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/TokenExpiredException.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Token JWT ou refresh expiré
// ============================================================
package com.foodprice.exception;

public class TokenExpiredException extends AuthException {

    public TokenExpiredException(String message) {
        super(message, "TOKEN_EXPIRED");
    }
}
