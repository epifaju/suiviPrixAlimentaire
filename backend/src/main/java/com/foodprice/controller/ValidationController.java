// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/ValidationController.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Endpoints validateur (file d'attente et actions)
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.common.PageResponse;
import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.dto.price.ValidationRequest;
import com.foodprice.entity.enums.EntrySource;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/validations")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('VALIDATOR', 'ADMIN')")
@Tag(name = "Validations", description = "Workflow de validation des relevés")
public class ValidationController {

    private static final int MAX_PAGE_SIZE = 50;

    private final PriceEntryService priceEntryService;

    @GetMapping("/pending")
    @Operation(summary = "Relevés en attente de validation")
    public ResponseEntity<ApiResponse<PageResponse<PriceEntryResponse>>> getPending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String source
    ) {
        Pageable pageable = buildPageable(page, size);
        var result = priceEntryService.getPendingValidations(pageable, parseSource(source));
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/anomalies")
    @Operation(summary = "Relevés suspects (score de confiance faible)")
    public ResponseEntity<ApiResponse<PageResponse<PriceEntryResponse>>> getAnomalies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String source
    ) {
        Pageable pageable = buildPageable(page, size);
        var result = priceEntryService.getAnomalies(pageable, parseSource(source));
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approuver un relevé")
    public ResponseEntity<ApiResponse<PriceEntryResponse>> approve(
            @PathVariable Long id,
            HttpServletRequest httpRequest
    ) {
        ValidationRequest request = new ValidationRequest("APPROVE", null, null);
        PriceEntryResponse response = priceEntryService.validateEntry(
                id,
                request,
                SecurityUtils.getCurrentUserId(),
                resolveClientIp(httpRequest)
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Rejeter un relevé")
    public ResponseEntity<ApiResponse<PriceEntryResponse>> reject(
            @PathVariable Long id,
            @RequestBody(required = false) ValidationRequest request,
            HttpServletRequest httpRequest
    ) {
        ValidationRequest validationRequest = request != null
                ? request
                : new ValidationRequest("REJECT", null, null);
        if (!"REJECT".equalsIgnoreCase(validationRequest.action())) {
            validationRequest = new ValidationRequest("REJECT", validationRequest.note(), validationRequest.correctedPrice());
        }
        PriceEntryResponse response = priceEntryService.validateEntry(
                id,
                validationRequest,
                SecurityUtils.getCurrentUserId(),
                resolveClientIp(httpRequest)
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/{id}/correct")
    @Operation(summary = "Corriger un relevé (nouvelle entrée approuvée)")
    public ResponseEntity<ApiResponse<PriceEntryResponse>> correct(
            @PathVariable Long id,
            @Valid @RequestBody ValidationRequest request,
            HttpServletRequest httpRequest
    ) {
        ValidationRequest validationRequest = new ValidationRequest(
                "CORRECT",
                request.note(),
                request.correctedPrice()
        );
        PriceEntryResponse response = priceEntryService.validateEntry(
                id,
                validationRequest,
                SecurityUtils.getCurrentUserId(),
                resolveClientIp(httpRequest)
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    private Pageable buildPageable(int page, int size) {
        int cappedSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(
                Math.max(page, 0),
                cappedSize,
                Sort.by(Sort.Direction.ASC, "confidenceScore").and(Sort.by(Sort.Direction.ASC, "createdAt"))
        );
    }

    private EntrySource parseSource(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        return EntrySource.valueOf(source.trim().toUpperCase());
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
