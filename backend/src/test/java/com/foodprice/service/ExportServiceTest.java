// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/ExportServiceTest.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.export.ExportFiltersDto;
import com.foodprice.repository.export.ExportQueryDao;
import com.foodprice.repository.export.ExportQueryDao.ExportSummaryRow;
import com.foodprice.repository.export.PriceExportRow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExportServiceTest {

    @Mock
    private ExportQueryDao exportQueryDao;

    @InjectMocks
    private ExportService exportService;

    @Test
    void should_generate_csv_with_header() {
        ExportFiltersDto filters = new ExportFiltersDto(
                LocalDate.now().minusDays(7), LocalDate.now(), null, null, null, null
        );
        when(exportQueryDao.findExportRows(filters)).thenReturn(List.of(
                new PriceExportRow(
                        LocalDate.now(),
                        "Riz",
                        "Marché Central",
                        "Bissau",
                        new BigDecimal("100"),
                        new BigDecimal("120"),
                        new BigDecimal("110"),
                        3L,
                        new BigDecimal("0.85"),
                        "Collector One"
                )
        ));

        byte[] csv = exportService.exportPricesCSV(filters);

        String content = new String(csv);
        String[] headerCols = content.lines().findFirst().orElse("").split(",");
        assertThat(headerCols).hasSize(10);
        assertThat(content.lines().count()).isGreaterThanOrEqualTo(2);
        assertThat(content).contains("produit").contains("Riz");
    }

    @Test
    void should_generate_pdf_bytes() {
        ExportFiltersDto filters = new ExportFiltersDto(
                LocalDate.now().minusDays(30), LocalDate.now(), null, null, null, null
        );
        when(exportQueryDao.fetchSummary(filters)).thenReturn(
                new ExportSummaryRow(10, 8, 2, 5, 3, new BigDecimal("150.50"))
        );
        when(exportQueryDao.findAvgByProductAndMarket(filters)).thenReturn(List.of());
        when(exportQueryDao.findTopVolatile(filters, 5)).thenReturn(List.of());

        byte[] pdf = exportService.exportReportPDF(filters);

        assertThat(pdf.length).isGreaterThan(100);
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }
}
