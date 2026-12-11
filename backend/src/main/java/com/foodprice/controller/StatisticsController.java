// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/StatisticsController.java
// Étape   : P2 – KPIs pilote
// Rôle    : Endpoints statistiques admin / analyste
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.common.PageResponse;
import com.foodprice.dto.stats.DashboardStatsDto;
import com.foodprice.dto.stats.ProductVolatilityDto;
import com.foodprice.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/stats")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
@Tag(name = "Statistics", description = "Statistiques et indicateurs")
public class StatisticsController {

    private static final int MAX_PAGE_SIZE = 50;

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard")
    @Operation(
            summary = "Tableau de bord",
            description = """
                    Indicateurs clés du jour et de la semaine (pilote) :
                    totalEntriesToday, approvalRate [J-6,J], activeMarketsToday,
                    weeklyActiveUsers (WAU via audit_logs depuis début J-6 UTC).
                    """
    )
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(statisticsService.getDashboardStats()));
    }

    @GetMapping("/volatility")
    @Operation(summary = "Produits les plus volatils", description = "Variation maximale sur 30 jours")
    public ResponseEntity<ApiResponse<PageResponse<ProductVolatilityDto>>> getVolatility(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE)
        );
        return ResponseEntity.ok(ApiResponse.ok(statisticsService.getMostVolatileProducts(pageable)));
    }
}
