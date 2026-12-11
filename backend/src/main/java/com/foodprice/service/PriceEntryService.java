// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/PriceEntryService.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Saisie, historique et workflow de validation des prix
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.dto.price.ValidationRequest;
import com.foodprice.dto.price.ValidationResponse;
import com.foodprice.entity.Market;
import com.foodprice.entity.PriceEntry;
import com.foodprice.entity.PriceValidation;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.EntrySource;
import com.foodprice.entity.enums.EntryStatus;
import com.foodprice.exception.DuplicateEntryException;
import com.foodprice.exception.InvalidEntryStateException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.exception.UnprocessableValidationException;
import com.foodprice.mapper.PriceEntryMapper;
import com.foodprice.mapper.PriceValidationMapper;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceEntryRepository;
import com.foodprice.repository.PriceValidationRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PriceEntryService {

    private final PriceEntryRepository priceEntryRepository;
    private final PriceValidationRepository priceValidationRepository;
    private final ProductRepository productRepository;
    private final MarketRepository marketRepository;
    private final UserRepository userRepository;
    private final PriceEntryMapper priceEntryMapper;
    private final PriceValidationMapper priceValidationMapper;
    private final AnomalyDetectionService anomalyDetectionService;
    private final AuditLogService auditLogService;

    @Transactional
    @PreAuthorize("hasAnyRole('COLLECTOR', 'VALIDATOR', 'ADMIN')")
    public PriceEntryResponse submitPrice(PriceEntryRequest request, Long collectorId, String ipAddress) {
        if (anomalyDetectionService.isDuplicate(request, collectorId)) {
            throw new DuplicateEntryException("Duplicate price entry within 30 minutes");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId(), "PRODUCT_NOT_FOUND"));
        Market market = marketRepository.findById(request.marketId())
                .orElseThrow(() -> new ResourceNotFoundException("Market not found: " + request.marketId(), "MARKET_NOT_FOUND"));
        User collector = userRepository.findById(collectorId)
                .orElseThrow(() -> new ResourceNotFoundException("Collector not found: " + collectorId, "USER_NOT_FOUND"));

        PriceEntry entry = new PriceEntry();
        entry.setProduct(product);
        entry.setMarket(market);
        entry.setCollector(collector);
        entry.setPrice(request.price());
        entry.setUnit(request.unit());
        entry.setPriceDate(request.priceDate());
        entry.setStatus(EntryStatus.PENDING);
        entry.setPhotoUrl(request.photoUrl());
        entry.setComment(request.comment());

        double score = anomalyDetectionService.computeConfidenceScore(entry);
        entry.setConfidenceScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));

        if (score < 0.5) {
            entry.setComment(appendSuspiciousFlag(entry.getComment()));
        }

        PriceEntry saved = priceEntryRepository.save(entry);

        auditLogService.log(
                collectorId,
                "PRICE_SUBMITTED",
                "price_entries",
                saved.getId(),
                "{\"productId\":" + product.getId() + ",\"marketId\":" + market.getId() + "}",
                ipAddress
        );

        return toFullResponse(saved.getId());
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('COLLECTOR', 'VALIDATOR', 'ADMIN')")
    public Page<PriceEntryResponse> getCollectorPending(Long collectorId, Pageable pageable) {
        return priceEntryRepository.findByCollector_IdAndStatus(collectorId, EntryStatus.PENDING, pageable)
                .map(entry -> toFullResponse(entry.getId()));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('COLLECTOR', 'VALIDATOR', 'ADMIN')")
    public Page<PriceEntryResponse> getCollectorHistory(
            Long collectorId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    ) {
        LocalDate fromDate = from != null ? from : LocalDate.now().minusMonths(1);
        LocalDate toDate = to != null ? to : LocalDate.now();
        return priceEntryRepository.findByCollector_IdAndPriceDateBetween(collectorId, fromDate, toDate, pageable)
                .map(entry -> toFullResponse(entry.getId()));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('VALIDATOR', 'ADMIN')")
    public PriceEntryResponse validateEntry(
            Long entryId,
            ValidationRequest request,
            Long validatorId,
            String ipAddress
    ) {
        PriceEntry entry = findEntryOrThrow(entryId);
        if (entry.getStatus() != EntryStatus.PENDING) {
            throw new InvalidEntryStateException("Only PENDING entries can be validated");
        }

        String action = request.action().trim().toUpperCase();
        User validator = userRepository.findById(validatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Validator not found: " + validatorId, "USER_NOT_FOUND"));

        return switch (action) {
            case "APPROVE" -> approveEntry(entry, validator, request, ipAddress);
            case "REJECT" -> rejectEntry(entry, validator, request, ipAddress);
            case "CORRECT" -> correctEntry(entry, validator, request, ipAddress);
            default -> throw new UnprocessableValidationException("Invalid validation action: " + action);
        };
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('VALIDATOR', 'ADMIN')")
    public Page<PriceEntryResponse> getPendingValidations(Pageable pageable, EntrySource source) {
        Page<PriceEntry> page = source == null
                ? priceEntryRepository.findByStatus(EntryStatus.PENDING, pageable)
                : priceEntryRepository.findByStatusAndSource(EntryStatus.PENDING, source, pageable);
        return page.map(entry -> toFullResponse(entry.getId()));
    }

    @Transactional(readOnly = true)
    public PriceEntryResponse getEntryById(Long entryId) {
        return toFullResponse(entryId);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('VALIDATOR', 'ADMIN')")
    public Page<PriceEntryResponse> getAnomalies(Pageable pageable, EntrySource source) {
        BigDecimal threshold = AnomalyDetectionService.anomalyThreshold();
        Page<PriceEntry> page = source == null
                ? priceEntryRepository.findAnomalies(threshold, pageable)
                : priceEntryRepository.findByStatusAndSourceAndConfidenceScoreLessThan(
                        EntryStatus.PENDING, source, threshold, pageable);
        return page.map(entry -> toFullResponse(entry.getId()));
    }

    private PriceEntryResponse approveEntry(
            PriceEntry entry,
            User validator,
            ValidationRequest request,
            String ipAddress
    ) {
        entry.setStatus(EntryStatus.APPROVED);
        BigDecimal boosted = entry.getConfidenceScore().add(new BigDecimal("0.10"));
        entry.setConfidenceScore(boosted.min(BigDecimal.ONE).setScale(2, RoundingMode.HALF_UP));
        priceEntryRepository.save(entry);

        saveValidation(entry, validator, "APPROVE", request.note(), entry.getPrice(), null);

        auditLogService.log(
                validator.getId(),
                "PRICE_VALIDATED",
                "price_entries",
                entry.getId(),
                "{\"action\":\"APPROVE\"}",
                ipAddress
        );

        return toFullResponse(entry.getId());
    }

    private PriceEntryResponse rejectEntry(
            PriceEntry entry,
            User validator,
            ValidationRequest request,
            String ipAddress
    ) {
        if (!StringUtils.hasText(request.note())) {
            throw new UnprocessableValidationException("Rejection note is required", "VALIDATION_NOTE_REQUIRED");
        }

        entry.setStatus(EntryStatus.REJECTED);
        priceEntryRepository.save(entry);

        saveValidation(entry, validator, "REJECT", request.note(), entry.getPrice(), null);

        auditLogService.log(
                validator.getId(),
                "PRICE_VALIDATED",
                "price_entries",
                entry.getId(),
                "{\"action\":\"REJECT\"}",
                ipAddress
        );

        return toFullResponse(entry.getId());
    }

    private PriceEntryResponse correctEntry(
            PriceEntry entry,
            User validator,
            ValidationRequest request,
            String ipAddress
    ) {
        if (request.correctedPrice() == null || request.correctedPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new UnprocessableValidationException("Corrected price is required for CORRECT action");
        }

        BigDecimal originalPrice = entry.getPrice();
        entry.setStatus(EntryStatus.CORRECTED);
        priceEntryRepository.save(entry);

        saveValidation(entry, validator, "CORRECT", request.note(), originalPrice, request.correctedPrice());

        PriceEntry correctedEntry = new PriceEntry();
        correctedEntry.setProduct(entry.getProduct());
        correctedEntry.setMarket(entry.getMarket());
        correctedEntry.setCollector(validator);
        correctedEntry.setPrice(request.correctedPrice());
        correctedEntry.setUnit(entry.getUnit());
        correctedEntry.setPriceDate(entry.getPriceDate());
        correctedEntry.setStatus(EntryStatus.APPROVED);
        correctedEntry.setConfidenceScore(BigDecimal.ONE);
        correctedEntry.setComment(entry.getComment());
        correctedEntry.setPhotoUrl(entry.getPhotoUrl());
        correctedEntry.setSource(entry.getSource());
        priceEntryRepository.save(correctedEntry);

        auditLogService.log(
                validator.getId(),
                "PRICE_VALIDATED",
                "price_entries",
                entry.getId(),
                "{\"action\":\"CORRECT\",\"correctedEntryId\":" + correctedEntry.getId() + "}",
                ipAddress
        );

        return toFullResponse(entry.getId());
    }

    private void saveValidation(
            PriceEntry entry,
            User validator,
            String action,
            String note,
            BigDecimal originalPrice,
            BigDecimal correctedPrice
    ) {
        PriceValidation validation = new PriceValidation();
        validation.setEntry(entry);
        validation.setValidator(validator);
        validation.setAction(action);
        validation.setNote(note);
        validation.setOriginalPrice(originalPrice);
        validation.setCorrectedPrice(correctedPrice);
        validation.setValidatedAt(Instant.now());
        priceValidationRepository.save(validation);
    }

    private PriceEntry findEntryOrThrow(Long id) {
        return priceEntryRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Price entry not found: " + id, "PRICE_ENTRY_NOT_FOUND"));
    }

    private PriceEntryResponse toFullResponse(Long entryId) {
        PriceEntry entry = findEntryOrThrow(entryId);
        PriceEntryResponse base = priceEntryMapper.toResponse(entry);
        List<ValidationResponse> validations = priceValidationRepository.findAllByEntryId(entryId).stream()
                .map(priceValidationMapper::toResponse)
                .toList();
        return new PriceEntryResponse(
                base.id(),
                base.product(),
                base.market(),
                base.collector(),
                base.price(),
                base.unit(),
                base.priceDate(),
                base.status(),
                base.source(),
                base.confidenceScore(),
                base.comment(),
                base.photoUrl(),
                validations,
                base.createdAt()
        );
    }

    private String appendSuspiciousFlag(String comment) {
        if (comment != null && comment.contains("SUSPICIOUS")) {
            return comment;
        }
        return comment == null || comment.isBlank()
                ? "SUSPICIOUS"
                : comment + " SUSPICIOUS";
    }
}
