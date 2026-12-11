// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/AdminCollectorAssignmentController.java
// Étape   : P1 – Admin assignations CRUD
// Rôle    : Endpoints ADMIN GET/POST/PUT /api/v1/admin/assignments
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.common.PageResponse;
import com.foodprice.dto.admin.AdminAssignmentCreateRequest;
import com.foodprice.dto.admin.AdminAssignmentResponse;
import com.foodprice.dto.admin.AdminAssignmentUpdateRequest;
import com.foodprice.service.AdminCollectorAssignmentService;
import com.foodprice.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/assignments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin assignments", description = "CRUD assignations collecteur (ADMIN)")
public class AdminCollectorAssignmentController {

    private static final int MAX_PAGE_SIZE = 50;

    private final AdminCollectorAssignmentService assignmentService;

    @GetMapping
    @Operation(summary = "Lister les assignations", description = "Pagination max 50 ; filtres collectorId, marketId, active")
    public ResponseEntity<ApiResponse<PageResponse<AdminAssignmentResponse>>> list(
            @RequestParam(required = false) Long collectorId,
            @RequestParam(required = false) Long marketId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return ResponseEntity.ok(ApiResponse.ok(
                assignmentService.list(collectorId, marketId, active, pageable)
        ));
    }

    @PostMapping
    @Operation(summary = "Créer une assignation")
    public ResponseEntity<ApiResponse<AdminAssignmentResponse>> create(
            @Valid @RequestBody AdminAssignmentCreateRequest request,
            HttpServletRequest httpRequest
    ) {
        AdminAssignmentResponse response = assignmentService.create(
                request,
                SecurityUtils.getCurrentUserId(),
                resolveClientIp(httpRequest)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Modifier une assignation",
            description = "Soft-delete via active=false (audit ASSIGNMENT_DELETE)"
    )
    public ResponseEntity<ApiResponse<AdminAssignmentResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody AdminAssignmentUpdateRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                assignmentService.update(
                        id,
                        request,
                        SecurityUtils.getCurrentUserId(),
                        resolveClientIp(httpRequest)
                )
        ));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
