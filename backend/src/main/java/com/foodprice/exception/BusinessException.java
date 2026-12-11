// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/BusinessException.java
// Étape   : P1 – Exceptions métier
// Rôle    : Erreur métier générique → HTTP 422
// ============================================================
package com.foodprice.exception;

public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String message) {
        this(message, "BUSINESS_ERROR");
    }

    public BusinessException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
