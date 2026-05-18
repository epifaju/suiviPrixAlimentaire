// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/ExportService.java
// Étape   : 10 – Dashboard admin, utilisateurs, exports
// Rôle    : Génération exports CSV (OpenCSV) et PDF (iText 7)
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.export.ExportFiltersDto;
import com.foodprice.repository.export.ExportQueryDao;
import com.foodprice.repository.export.ExportQueryDao.ExportSummaryRow;
import com.foodprice.repository.export.ExportQueryDao.VolatileProductRow;
import com.foodprice.repository.export.PriceExportRow;
import com.foodprice.repository.export.ProductMarketAvgRow;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ExportService {

    private static final DeviceRgb PRIMARY = new DeviceRgb(26, 82, 118);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ExportQueryDao exportQueryDao;

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public byte[] exportPricesCSV(ExportFiltersDto filters) {
        List<PriceExportRow> rows = exportQueryDao.findExportRows(filters);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             CSVWriter writer = new CSVWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            writer.writeNext(new String[]{
                    "date", "produit", "marche", "ville", "prix_min", "prix_max",
                    "prix_moyen", "nb_releves", "score_confiance", "collecteur"
            });
            for (PriceExportRow row : rows) {
                writer.writeNext(new String[]{
                        row.priceDate().toString(),
                        row.productName(),
                        row.marketName(),
                        row.cityName(),
                        decimal(row.minPrice()),
                        decimal(row.maxPrice()),
                        decimal(row.avgPrice()),
                        String.valueOf(row.entryCount()),
                        decimal(row.avgConfidence()),
                        row.collectorName()
                });
            }
            writer.flush();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("CSV export failed", ex);
        }
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public byte[] exportReportPDF(ExportFiltersDto filters) {
        ExportSummaryRow summary = exportQueryDao.fetchSummary(filters);
        List<ProductMarketAvgRow> averages = exportQueryDao.findAvgByProductAndMarket(filters);
        List<VolatileProductRow> volatileProducts = exportQueryDao.findTopVolatile(filters, 5);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            pdf.addEventHandler(PdfDocumentEvent.END_PAGE, new FooterHandler());
            Document document = new Document(pdf);
            document.setMargins(48, 48, 64, 48);

            addCoverPage(document, filters);
            addGlobalStatsSection(document, summary);
            addAveragesSection(document, averages);
            addVolatilitySection(document, volatileProducts);

            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("PDF export failed", ex);
        }
    }

    private void addCoverPage(Document document, ExportFiltersDto filters) {
        document.add(new Paragraph("Rapport des prix alimentaires")
                .setFontSize(22)
                .setBold()
                .setFontColor(PRIMARY)
                .setMarginBottom(16));
        document.add(new Paragraph("Période : " + periodLabel(filters))
                .setFontSize(12));
        document.add(new Paragraph("Filtres appliqués : " + filtersDescription(filters))
                .setFontSize(11)
                .setMarginBottom(8));
        document.add(new Paragraph("Généré le : " + LocalDateTime.now().format(DATETIME_FMT))
                .setFontSize(10)
                .setItalic());
        document.add(new Paragraph("\n"));
    }

    private void addGlobalStatsSection(Document document, ExportSummaryRow summary) {
        document.add(sectionTitle("1. Statistiques globales"));
        Table table = new Table(UnitValue.createPercentArray(new float[]{50, 50}))
                .useAllAvailableWidth();
        addStatRow(table, "Total relevés", String.valueOf(summary.totalEntries()));
        addStatRow(table, "Relevés approuvés", String.valueOf(summary.approvedCount()));
        addStatRow(table, "En attente", String.valueOf(summary.pendingCount()));
        addStatRow(table, "Produits distincts", String.valueOf(summary.distinctProducts()));
        addStatRow(table, "Marchés distincts", String.valueOf(summary.distinctMarkets()));
        addStatRow(table, "Prix moyen global", decimal(summary.globalAvgPrice()) + " FCFA");
        document.add(table);
        document.add(new Paragraph("\n"));
    }

    private void addAveragesSection(Document document, List<ProductMarketAvgRow> averages) {
        document.add(sectionTitle("2. Prix moyens par produit et marché"));
        Table table = new Table(UnitValue.createPercentArray(new float[]{30, 30, 15, 15, 10}))
                .useAllAvailableWidth();
        Stream.of("Produit", "Marché", "Ville", "Prix moyen", "Relevés")
                .forEach(h -> table.addHeaderCell(headerCell(h)));
        for (ProductMarketAvgRow row : averages) {
            table.addCell(bodyCell(row.productName()));
            table.addCell(bodyCell(row.marketName()));
            table.addCell(bodyCell(row.cityName()));
            table.addCell(bodyCell(decimal(row.avgPrice())));
            table.addCell(bodyCell(String.valueOf(row.entryCount())));
        }
        document.add(table);
        document.add(new Paragraph("\n"));
    }

    private void addVolatilitySection(Document document, List<VolatileProductRow> volatileProducts) {
        document.add(sectionTitle("3. Top 5 produits volatils"));
        Table table = new Table(UnitValue.createPercentArray(new float[]{35, 20, 15, 15, 15}))
                .useAllAvailableWidth();
        Stream.of("Produit", "Catégorie", "Variation %", "Min", "Max")
                .forEach(h -> table.addHeaderCell(headerCell(h)));
        for (VolatileProductRow row : volatileProducts) {
            table.addCell(bodyCell(row.productName()));
            table.addCell(bodyCell(row.category()));
            table.addCell(bodyCell(decimal(row.volatilityPct()) + " %"));
            table.addCell(bodyCell(decimal(row.minPrice())));
            table.addCell(bodyCell(decimal(row.maxPrice())));
        }
        document.add(table);
    }

    private Paragraph sectionTitle(String text) {
        return new Paragraph(text)
                .setFontSize(14)
                .setBold()
                .setFontColor(PRIMARY)
                .setMarginBottom(8);
    }

    private void addStatRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setFontSize(10)));
        table.addCell(new Cell().add(new Paragraph(value).setBold().setFontSize(10)));
    }

    private Cell headerCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setBold().setFontColor(DeviceRgb.WHITE))
                .setBackgroundColor(PRIMARY)
                .setTextAlignment(TextAlignment.CENTER);
    }

    private Cell bodyCell(String text) {
        return new Cell().add(new Paragraph(text).setFontSize(9));
    }

    private String periodLabel(ExportFiltersDto filters) {
        LocalDate from = filters.dateFrom() != null ? filters.dateFrom() : LocalDate.now().minusDays(30);
        LocalDate to = filters.dateTo() != null ? filters.dateTo() : LocalDate.now();
        return from.format(DATE_FMT) + " – " + to.format(DATE_FMT);
    }

    private String filtersDescription(ExportFiltersDto filters) {
        return Stream.of(
                        filters.cityId() != null ? "ville=" + filters.cityId() : null,
                        filters.productId() != null ? "produit=" + filters.productId() : null,
                        filters.marketId() != null ? "marché=" + filters.marketId() : null,
                        filters.status() != null ? "statut=" + filters.status() : null
                )
                .filter(s -> s != null)
                .collect(Collectors.joining(", "));
    }

    private String decimal(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static class FooterHandler implements IEventHandler {
        @Override
        public void handleEvent(Event event) {
            PdfDocumentEvent docEvent = (PdfDocumentEvent) event;
            PdfDocument pdfDoc = docEvent.getDocument();
            PdfPage page = docEvent.getPage();
            int pageNumber = pdfDoc.getPageNumber(page);
            Rectangle pageSize = page.getPageSize();
            Canvas canvas = new Canvas(page, pageSize);
            canvas.showTextAligned(
                    new Paragraph("Page " + pageNumber + " — Données à titre indicatif")
                            .setFontSize(8)
                            .setItalic(),
                    pageSize.getWidth() / 2,
                    28,
                    TextAlignment.CENTER
            );
            canvas.close();
        }
    }
}
