// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/AuditLogService.java
// Étape   : 3 – Auth & Sécurité
// Rôle    : Journalisation des actions sensibles (auth)
// ============================================================
package com.foodprice.service;

import com.foodprice.entity.AuditLog;
import com.foodprice.entity.User;
import com.foodprice.repository.AuditLogRepository;
import com.foodprice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void log(Long userId, String action, String entityType, Long entityId, String payload, String ipAddress) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setPayload(payload);
        auditLog.setIpAddress(ipAddress);

        if (userId != null) {
            User user = userRepository.getReferenceById(userId);
            auditLog.setUser(user);
        }

        auditLogRepository.save(auditLog);
    }
}
