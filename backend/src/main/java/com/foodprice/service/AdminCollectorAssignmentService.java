// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/AdminCollectorAssignmentService.java
// Étape   : P1 – Admin assignations CRUD
// Rôle    : CRUD admin des assignations collecteur (soft-delete)
// ============================================================
package com.foodprice.service;

import com.foodprice.common.PageResponse;
import com.foodprice.dto.admin.AdminAssignmentCreateRequest;
import com.foodprice.dto.admin.AdminAssignmentResponse;
import com.foodprice.dto.admin.AdminAssignmentUpdateRequest;
import com.foodprice.dto.market.MarketResponse;
import com.foodprice.entity.CollectorAssignment;
import com.foodprice.entity.Market;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.BusinessException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.MarketMapper;
import com.foodprice.repository.CollectorAssignmentRepository;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminCollectorAssignmentService {

    private final CollectorAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final MarketRepository marketRepository;
    private final MarketMapper marketMapper;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PageResponse<AdminAssignmentResponse> list(
            Long collectorId,
            Long marketId,
            Boolean active,
            Pageable pageable
    ) {
        Page<AdminAssignmentResponse> page = assignmentRepository
                .findFilteredForAdmin(collectorId, marketId, active, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    @Transactional
    public AdminAssignmentResponse create(
            AdminAssignmentCreateRequest request,
            Long adminId,
            String ipAddress
    ) {
        User collector = requireCollector(request.collectorId());
        Market market = requireMarket(request.marketId());
        validateDateRange(request.startDate(), request.endDate());

        CollectorAssignment assignment = new CollectorAssignment();
        assignment.setCollector(collector);
        assignment.setMarket(market);
        assignment.setStartDate(request.startDate());
        assignment.setEndDate(request.endDate());
        assignment.setActive(true);
        if (adminId != null) {
            assignment.setAssignedBy(userRepository.getReferenceById(adminId));
        }

        CollectorAssignment saved = assignmentRepository.save(assignment);
        auditLogService.log(
                adminId,
                "ASSIGNMENT_CREATE",
                "collector_assignments",
                saved.getId(),
                "{\"collectorId\":" + collector.getId() + ",\"marketId\":" + market.getId() + "}",
                ipAddress
        );
        return toResponse(requireDetailed(saved.getId()));
    }

    @Transactional
    public AdminAssignmentResponse update(
            Long id,
            AdminAssignmentUpdateRequest request,
            Long adminId,
            String ipAddress
    ) {
        CollectorAssignment assignment = requireDetailed(id);

        if (request.marketId() != null) {
            assignment.setMarket(requireMarket(request.marketId()));
        }
        if (request.startDate() != null) {
            assignment.setStartDate(request.startDate());
        }
        if (request.endDate() != null) {
            assignment.setEndDate(request.endDate());
        }
        validateDateRange(assignment.getStartDate(), assignment.getEndDate());

        boolean wasActive = Boolean.TRUE.equals(assignment.getActive());
        if (request.active() != null) {
            assignment.setActive(request.active());
        }

        CollectorAssignment saved = assignmentRepository.save(assignment);

        String action = wasActive && Boolean.FALSE.equals(saved.getActive())
                ? "ASSIGNMENT_DELETE"
                : "ASSIGNMENT_UPDATE";
        auditLogService.log(
                adminId,
                action,
                "collector_assignments",
                saved.getId(),
                "{\"active\":" + saved.getActive() + "}",
                ipAddress
        );
        return toResponse(requireDetailed(saved.getId()));
    }

    private User requireCollector(Long collectorId) {
        User user = userRepository.findById(collectorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Collector not found: " + collectorId,
                        "USER_NOT_FOUND"
                ));
        if (user.getRole() != UserRole.COLLECTOR
                && user.getRole() != UserRole.VALIDATOR
                && user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(
                    "User is not eligible for collector assignment",
                    "INVALID_COLLECTOR_ROLE"
            );
        }
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BusinessException("Collector account is inactive", "COLLECTOR_INACTIVE");
        }
        return user;
    }

    private Market requireMarket(Long marketId) {
        return marketRepository.findByIdWithCity(marketId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Market not found: " + marketId,
                        "MARKET_NOT_FOUND"
                ));
    }

    private CollectorAssignment requireDetailed(Long id) {
        return assignmentRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Assignment not found: " + id,
                        "ASSIGNMENT_NOT_FOUND"
                ));
    }

    private void validateDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException(
                    "endDate must be on or after startDate",
                    "INVALID_ASSIGNMENT_DATES"
            );
        }
    }

    private AdminAssignmentResponse toResponse(CollectorAssignment assignment) {
        MarketResponse market = marketMapper.toResponse(assignment.getMarket());
        market = new MarketResponse(
                market.id(),
                market.name(),
                market.city(),
                market.address(),
                market.lat(),
                market.lng(),
                market.marketType(),
                market.schedule(),
                market.isActive(),
                0L,
                market.createdAt()
        );
        return new AdminAssignmentResponse(
                assignment.getId(),
                assignment.getCollector().getId(),
                assignment.getCollector().getFullName(),
                assignment.getCollector().getEmail(),
                market,
                assignment.getStartDate(),
                assignment.getEndDate(),
                Boolean.TRUE.equals(assignment.getActive()),
                assignment.getCreatedAt()
        );
    }
}
