// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/admin/AdminAssignmentCreateRequest.java
// Étape   : P1 – Admin assignations CRUD
// Rôle    : DTO création d'assignation collecteur ↔ marché
// ============================================================
package com.foodprice.dto.admin;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AdminAssignmentCreateRequest(
        @NotNull Long collectorId,
        @NotNull Long marketId,
        @NotNull LocalDate startDate,
        LocalDate endDate
) {
}
