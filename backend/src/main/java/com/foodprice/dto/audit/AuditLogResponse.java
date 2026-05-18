// ============================================================
// Fichier : backend/src/main/java/com/foodprice/dto/audit/AuditLogResponse.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : DTO lecture journal d'audit
// ============================================================
package com.foodprice.dto.audit;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        Instant createdAt,
        Long userId,
        String userEmail,
        String userFullName,
        String action,
        String entityType,
        Long entityId,
        String ipAddress
) {
}
