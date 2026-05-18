// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/CollectorAssignmentService.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Consultation des assignations collecteur
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.CollectorAssignmentResponse;
import com.foodprice.entity.CollectorAssignment;
import com.foodprice.mapper.CollectorAssignmentMapper;
import com.foodprice.repository.CollectorAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectorAssignmentService {

    private final CollectorAssignmentRepository assignmentRepository;
    private final CollectorAssignmentMapper assignmentMapper;

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('COLLECTOR', 'VALIDATOR', 'ADMIN')")
    public List<CollectorAssignmentResponse> getAssignments(Long collectorId) {
        return assignmentRepository.findByCollector_IdAndActiveTrue(collectorId).stream()
                .map(this::toResponseWithPriceCount)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('COLLECTOR', 'VALIDATOR', 'ADMIN')")
    public List<CollectorAssignmentResponse> getTodayAssignments(Long collectorId) {
        return assignmentRepository.findActiveForCollectorOnDate(collectorId, LocalDate.now()).stream()
                .map(this::toResponseWithPriceCount)
                .toList();
    }

    private CollectorAssignmentResponse toResponseWithPriceCount(CollectorAssignment assignment) {
        CollectorAssignmentResponse base = assignmentMapper.toResponse(assignment);
        return new CollectorAssignmentResponse(
                base.id(),
                base.market(),
                base.startDate(),
                base.endDate(),
                base.active()
        );
    }
}
