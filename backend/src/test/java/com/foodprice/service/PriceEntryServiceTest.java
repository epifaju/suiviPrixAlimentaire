// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/PriceEntryServiceTest.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Tests unitaires PriceEntryService
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.dto.price.ValidationRequest;
import com.foodprice.exception.UnprocessableValidationException;
import com.foodprice.dto.product.ProductResponse;
import com.foodprice.entity.Market;
import com.foodprice.entity.PriceEntry;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.EntryStatus;
import com.foodprice.entity.PriceValidation;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.DuplicateEntryException;
import com.foodprice.exception.InvalidEntryStateException;
import com.foodprice.mapper.PriceEntryMapper;
import com.foodprice.mapper.PriceValidationMapper;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceEntryRepository;
import com.foodprice.repository.PriceValidationRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceEntryServiceTest {

    @Mock
    private PriceEntryRepository priceEntryRepository;

    @Mock
    private PriceValidationRepository priceValidationRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private MarketRepository marketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PriceEntryMapper priceEntryMapper;

    @Mock
    private PriceValidationMapper priceValidationMapper;

    @Mock
    private AnomalyDetectionService anomalyDetectionService;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private PriceEntryService priceEntryService;

    @Test
    void should_submit_valid_price_entry() {
        PriceEntryRequest request = new PriceEntryRequest(
                1L, 2L, new BigDecimal("88.00"), "kg", LocalDate.now(), "Note", null
        );

        stubReferences();
        when(anomalyDetectionService.isDuplicate(request, 5L)).thenReturn(false);
        when(anomalyDetectionService.computeConfidenceScore(any(PriceEntry.class))).thenReturn(0.95);

        PriceEntry saved = buildSavedEntry(10L, EntryStatus.PENDING, new BigDecimal("0.95"), "Note");
        when(priceEntryRepository.save(any(PriceEntry.class))).thenReturn(saved);
        when(priceEntryRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(saved));
        when(priceValidationRepository.findAllByEntryId(10L)).thenReturn(List.of());
        when(priceEntryMapper.toResponse(saved)).thenReturn(buildResponse(saved));

        PriceEntryResponse result = priceEntryService.submitPrice(request, 5L, "127.0.0.1");

        assertThat(result.id()).isEqualTo(10L);
        verify(auditLogService).log(eq(5L), eq("PRICE_SUBMITTED"), eq("price_entries"), eq(10L), any(), eq("127.0.0.1"));
    }

    @Test
    void should_throw_when_duplicate_detected() {
        PriceEntryRequest request = new PriceEntryRequest(
                1L, 2L, new BigDecimal("88.00"), "kg", LocalDate.now(), null, null
        );
        when(anomalyDetectionService.isDuplicate(request, 5L)).thenReturn(true);

        assertThatThrownBy(() -> priceEntryService.submitPrice(request, 5L, "127.0.0.1"))
                .isInstanceOf(DuplicateEntryException.class);

        verify(priceEntryRepository, never()).save(any());
    }

    @Test
    void should_flag_suspicious_comment_when_anomaly_score_is_low() {
        PriceEntryRequest request = new PriceEntryRequest(
                1L, 2L, new BigDecimal("200.00"), "kg", LocalDate.now(), "Terrain", null
        );

        stubReferences();
        when(anomalyDetectionService.isDuplicate(request, 5L)).thenReturn(false);
        when(anomalyDetectionService.computeConfidenceScore(any(PriceEntry.class))).thenReturn(0.3);

        ArgumentCaptor<PriceEntry> captor = ArgumentCaptor.forClass(PriceEntry.class);
        PriceEntry saved = buildSavedEntry(11L, EntryStatus.PENDING, new BigDecimal("0.30"), "Terrain SUSPICIOUS");
        when(priceEntryRepository.save(captor.capture())).thenReturn(saved);
        when(priceEntryRepository.findByIdWithDetails(11L)).thenReturn(Optional.of(saved));
        when(priceValidationRepository.findAllByEntryId(11L)).thenReturn(List.of());
        when(priceEntryMapper.toResponse(saved)).thenReturn(buildResponse(saved));

        priceEntryService.submitPrice(request, 5L, "127.0.0.1");

        assertThat(captor.getValue().getComment()).contains("SUSPICIOUS");
    }

    @Test
    void should_submit_without_suspicious_flag_when_score_is_normal() {
        PriceEntryRequest request = new PriceEntryRequest(
                1L, 2L, new BigDecimal("85.00"), "kg", LocalDate.now(), "OK", null
        );

        stubReferences();
        when(anomalyDetectionService.isDuplicate(request, 5L)).thenReturn(false);
        when(anomalyDetectionService.computeConfidenceScore(any(PriceEntry.class))).thenReturn(0.95);

        ArgumentCaptor<PriceEntry> captor = ArgumentCaptor.forClass(PriceEntry.class);
        PriceEntry saved = buildSavedEntry(12L, EntryStatus.PENDING, new BigDecimal("0.95"), "OK");
        when(priceEntryRepository.save(captor.capture())).thenReturn(saved);
        when(priceEntryRepository.findByIdWithDetails(12L)).thenReturn(Optional.of(saved));
        when(priceValidationRepository.findAllByEntryId(12L)).thenReturn(List.of());
        when(priceEntryMapper.toResponse(saved)).thenReturn(buildResponse(saved));

        priceEntryService.submitPrice(request, 5L, "127.0.0.1");

        assertThat(captor.getValue().getComment()).isEqualTo("OK");
    }

    @Test
    void should_approve_pending_entry() {
        PriceEntry pending = buildSavedEntry(20L, EntryStatus.PENDING, new BigDecimal("0.90"), "Note");
        User validator = new User();
        validator.setId(3L);
        validator.setRole(UserRole.VALIDATOR);

        when(priceEntryRepository.findByIdWithDetails(20L)).thenReturn(Optional.of(pending));
        when(userRepository.findById(3L)).thenReturn(Optional.of(validator));
        when(priceEntryRepository.save(any(PriceEntry.class))).thenAnswer(inv -> inv.getArgument(0));
        when(priceValidationRepository.findAllByEntryId(20L)).thenReturn(List.of());
        when(priceEntryMapper.toResponse(any())).thenReturn(buildResponse(pending));

        PriceEntryResponse result = priceEntryService.validateEntry(
                20L, new ValidationRequest("APPROVE", null, null), 3L, "127.0.0.1"
        );

        assertThat(pending.getStatus()).isEqualTo(EntryStatus.APPROVED);
        assertThat(result.id()).isEqualTo(20L);
        verify(priceValidationRepository).save(any(PriceValidation.class));
    }

    @Test
    void should_reject_without_note() {
        PriceEntry pending = buildSavedEntry(21L, EntryStatus.PENDING, new BigDecimal("0.90"), null);
        User validator = new User();
        validator.setId(3L);

        when(priceEntryRepository.findByIdWithDetails(21L)).thenReturn(Optional.of(pending));
        when(userRepository.findById(3L)).thenReturn(Optional.of(validator));

        assertThatThrownBy(() -> priceEntryService.validateEntry(
                21L, new ValidationRequest("REJECT", "  ", null), 3L, "127.0.0.1"
        )).isInstanceOf(UnprocessableValidationException.class);
    }

    @Test
    void should_correct_entry_and_create_approved_copy() {
        PriceEntry pending = buildSavedEntry(22L, EntryStatus.PENDING, new BigDecimal("0.40"), "Low");
        User validator = new User();
        validator.setId(3L);
        validator.setRole(UserRole.VALIDATOR);

        when(priceEntryRepository.findByIdWithDetails(22L)).thenReturn(Optional.of(pending));
        when(userRepository.findById(3L)).thenReturn(Optional.of(validator));
        when(priceEntryRepository.save(any(PriceEntry.class))).thenAnswer(inv -> {
            PriceEntry e = inv.getArgument(0);
            if (e.getId() == null) {
                e.setId(99L);
            }
            return e;
        });
        when(priceValidationRepository.findAllByEntryId(22L)).thenReturn(List.of());
        when(priceEntryMapper.toResponse(any())).thenReturn(buildResponse(pending));

        priceEntryService.validateEntry(
                22L,
                new ValidationRequest("CORRECT", "Erreur de saisie", new BigDecimal("95.00")),
                3L,
                "127.0.0.1"
        );

        assertThat(pending.getStatus()).isEqualTo(EntryStatus.CORRECTED);
        verify(priceEntryRepository, org.mockito.Mockito.atLeast(2)).save(any(PriceEntry.class));
    }

    @Test
    void should_reject_validation_on_non_pending_entry() {
        PriceEntry approved = buildSavedEntry(23L, EntryStatus.APPROVED, new BigDecimal("0.90"), null);
        when(priceEntryRepository.findByIdWithDetails(23L)).thenReturn(Optional.of(approved));

        assertThatThrownBy(() -> priceEntryService.validateEntry(
                23L, new ValidationRequest("APPROVE", null, null), 3L, "127.0.0.1"
        )).isInstanceOf(InvalidEntryStateException.class);
    }

    private void stubReferences() {
        Product product = new Product();
        product.setId(1L);
        Market market = new Market();
        market.setId(2L);
        User collector = new User();
        collector.setId(5L);
        collector.setRole(UserRole.COLLECTOR);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(marketRepository.findById(2L)).thenReturn(Optional.of(market));
        when(userRepository.findById(5L)).thenReturn(Optional.of(collector));
    }

    private PriceEntry buildSavedEntry(Long id, EntryStatus status, BigDecimal score, String comment) {
        Product product = new Product();
        product.setId(1L);
        product.setName("Riz");
        product.setCategory("Céréales");
        product.setDefaultUnit("kg");
        product.setVariants("[]");
        product.setActive(true);
        product.setCreatedAt(Instant.now());

        Market market = new Market();
        market.setId(2L);
        market.setName("Marché test");

        User collector = new User();
        collector.setId(5L);
        collector.setEmail("collector@foodprice.local");
        collector.setFullName("Collector");
        collector.setRole(UserRole.COLLECTOR);
        collector.setActive(true);

        PriceEntry entry = new PriceEntry();
        entry.setId(id);
        entry.setProduct(product);
        entry.setMarket(market);
        entry.setCollector(collector);
        entry.setPrice(new BigDecimal("88.00"));
        entry.setUnit("kg");
        entry.setPriceDate(LocalDate.now());
        entry.setStatus(status);
        entry.setConfidenceScore(score);
        entry.setComment(comment);
        entry.setCreatedAt(Instant.now());
        return entry;
    }

    private PriceEntryResponse buildResponse(PriceEntry entry) {
        ProductResponse product = new ProductResponse(
                entry.getProduct().getId(),
                entry.getProduct().getName(),
                null,
                entry.getProduct().getCategory(),
                entry.getProduct().getCategoryPt(),
                entry.getProduct().getDefaultUnit(),
                List.of(),
                entry.getProduct().getDescription(),
                entry.getProduct().getDescriptionPt(),
                entry.getProduct().getImageUrl(),
                true,
                entry.getProduct().getCreatedAt()
        );
        return new PriceEntryResponse(
                entry.getId(),
                product,
                null,
                null,
                entry.getPrice(),
                entry.getUnit(),
                entry.getPriceDate(),
                entry.getStatus(),
                entry.getSource(),
                entry.getConfidenceScore(),
                entry.getComment(),
                null,
                List.of(),
                entry.getCreatedAt()
        );
    }
}
