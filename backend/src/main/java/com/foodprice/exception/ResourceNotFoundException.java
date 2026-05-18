// ============================================================
// Fichier : backend/src/main/java/com/foodprice/exception/ResourceNotFoundException.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Ressource introuvable (404)
// ============================================================
package com.foodprice.exception;

public class ResourceNotFoundException extends RuntimeException {

    private final String code;

    public ResourceNotFoundException(String message) {
        this(message, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
