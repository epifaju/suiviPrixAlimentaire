// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/AuditLogQueryService.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Consultation paginée du journal d'audit (lecture seule)
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.audit.AuditLogResponse;
import com.foodprice.entity.AuditLog;
import com.foodprice.entity.User;
import com.foodprice.repository.audit.AuditLogQueryDao;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AuditLogQueryService {

    private final AuditLogQueryDao auditLogQueryDao;

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<AuditLogResponse> getAuditLogs(
            String action,
            Long userId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    ) {
        return auditLogQueryDao.findFiltered(action, userId, from, to, pageable).map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        User user = log.getUser();
        return new AuditLogResponse(
                log.getId(),
                log.getCreatedAt(),
                user != null ? user.getId() : null,
                user != null ? user.getEmail() : null,
                user != null ? user.getFullName() : null,
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getIpAddress()
        );
    }
}
