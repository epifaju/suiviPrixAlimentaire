// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/admin/AdminAssignmentUpdateRequest.java
// Étape   : P1 – Admin assignations CRUD
// Rôle    : DTO mise à jour / soft-delete (active=false) d'assignation
// ============================================================
package com.foodprice.dto.admin;

import java.time.LocalDate;

public record AdminAssignmentUpdateRequest(
        Long marketId,
        LocalDate startDate,
        LocalDate endDate,
        Boolean active
) {
}
