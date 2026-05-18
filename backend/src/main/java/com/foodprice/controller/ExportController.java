// ============================================================
// Fichier : backend/src/main/java/com/foodprice/controller/ExportController.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Téléchargement exports CSV et PDF
// ============================================================
package com.foodprice.controller;

import com.foodprice.dto.export.ExportFiltersDto;
import com.foodprice.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin/export")
@RequiredArgsConstructor
@Tag(name = "Export", description = "Exports CSV et PDF")
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/csv")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Export CSV des prix", description = "Colonnes agrégées par date, produit, marché et collecteur")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Long marketId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String status
    ) {
        ExportFiltersDto filters = new ExportFiltersDto(dateFrom, dateTo, productId, marketId, cityId, status);
        byte[] data = exportService.exportPricesCSV(filters);
        String filename = "prix_alimentaires_" + LocalDate.now() + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
                .body(data);
    }

    @GetMapping("/pdf")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Rapport PDF", description = "Synthèse statistique avec filtres date et ville")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) Long cityId
    ) {
        ExportFiltersDto filters = new ExportFiltersDto(dateFrom, dateTo, null, null, cityId, null);
        byte[] data = exportService.exportReportPDF(filters);
        String filename = "rapport_prix_" + LocalDate.now() + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }
}
