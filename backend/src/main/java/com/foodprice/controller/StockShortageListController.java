// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/StockShortageListController.java
// Étape   : P1 – Stock shortages pagination
// Rôle    : GET paginé /api/v1/stock-shortages (PageResponse, max 50)
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.common.PageResponse;
import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.service.StockShortageQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stock-shortages")
@RequiredArgsConstructor
@Tag(name = "Stock shortages", description = "Signalements de rupture (Phase 2)")
public class StockShortageListController {

    private static final int MAX_PAGE_SIZE = 50;

    private final StockShortageQueryService stockShortageQueryService;

    @GetMapping
    @Operation(
            summary = "Lister les ruptures signalées",
            description = "Réponse paginée PageResponse (size max 50). Filtres : marketId, cityId, status (défaut REPORTED)."
    )
    public ResponseEntity<ApiResponse<PageResponse<StockShortageResponse>>> list(
            @RequestParam(required = false) Long marketId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) ShortageStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "reportedAt")
        );
        return ResponseEntity.ok(ApiResponse.ok(
                stockShortageQueryService.list(marketId, cityId, status, pageable)
        ));
    }
}
