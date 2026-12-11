// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/CollectorController.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Endpoints collecteur (saisie et assignations)
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.common.PageResponse;
import com.foodprice.dto.price.CollectorAssignmentResponse;
import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.service.CollectorAssignmentService;
import com.foodprice.service.PriceEntryService;
import com.foodprice.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/collector")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('COLLECTOR', 'VALIDATOR', 'ADMIN')")
@Tag(name = "Collector", description = "Saisie des prix et assignations terrain")
public class CollectorController {

    private static final int MAX_PAGE_SIZE = 50;

    private final PriceEntryService priceEntryService;
    private final CollectorAssignmentService assignmentService;

    @PostMapping("/prices")
    @Operation(summary = "Soumettre un relevé de prix")
    public ResponseEntity<ApiResponse<PriceEntryResponse>> submitPrice(
            @Valid @RequestBody PriceEntryRequest request,
            HttpServletRequest httpRequest
    ) {
        Long collectorId = SecurityUtils.getCurrentUserId();
        PriceEntryResponse response = priceEntryService.submitPrice(
                request,
                collectorId,
                resolveClientIp(httpRequest)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @GetMapping("/prices/pending")
    @Operation(summary = "Relevés en attente du collecteur")
    public ResponseEntity<ApiResponse<PageResponse<PriceEntryResponse>>> getPending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = buildPageable(page, size);
        var result = priceEntryService.getCollectorPending(SecurityUtils.getCurrentUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/prices/history")
    @Operation(summary = "Historique des relevés du collecteur")
    public ResponseEntity<ApiResponse<PageResponse<PriceEntryResponse>>> getHistory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = buildPageable(page, size);
        var result = priceEntryService.getCollectorHistory(SecurityUtils.getCurrentUserId(), from, to, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/assignments")
    @Operation(summary = "Assignations actives du collecteur")
    public ResponseEntity<ApiResponse<List<CollectorAssignmentResponse>>> getAssignments() {
        List<CollectorAssignmentResponse> assignments = assignmentService.getAssignments(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok(assignments));
    }

    @GetMapping("/assignments/today")
    @Operation(summary = "Marchés assignés pour aujourd'hui")
    public ResponseEntity<ApiResponse<List<CollectorAssignmentResponse>>> getTodayAssignments() {
        List<CollectorAssignmentResponse> assignments = assignmentService.getTodayAssignments(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok(assignments));
    }

    private Pageable buildPageable(int page, int size) {
        int cappedSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(
                Math.max(page, 0),
                cappedSize,
                Sort.by(Sort.Order.desc("priceDate"), Sort.Order.desc("createdAt"))
        );
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
