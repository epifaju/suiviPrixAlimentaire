// ============================================================
// Fichier : backend/src/main/java/com/foodprice/util/SecurityUtils.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Utilitaires contexte sécurité courant
// ============================================================
package com.foodprice.util;

import com.foodprice.security.SecurityUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SecurityUser securityUser) {
            return securityUser.getUser().getId();
        }
        return null;
    }
}
