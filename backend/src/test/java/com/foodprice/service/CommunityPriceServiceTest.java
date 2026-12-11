// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/CommunityPriceServiceTest.java
// Étape   : P1 – Contribution communautaire
// Rôle    : Tests quota 5/jour + happy path community submit
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.PriceEntryRequest;
import com.foodprice.dto.price.PriceEntryResponse;
import com.foodprice.entity.Market;
import com.foodprice.entity.PriceEntry;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.EntrySource;
import com.foodprice.exception.CommunityLimitException;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.PriceEntryRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommunityPriceServiceTest {

    @Mock
    private PriceEntryRepository priceEntryRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private MarketRepository marketRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AnomalyDetectionService anomalyDetectionService;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private PriceEntryService priceEntryService;

    @InjectMocks
    private CommunityPriceService communityPriceService;

    @Test
    void should_reject_submit_when_daily_community_quota_reached() {
        PriceEntryRequest request = request();
        when(priceEntryRepository.countByCollectorAndSourceSince(
                eq(7L), eq(EntrySource.COMMUNITY), any(Instant.class)
        )).thenReturn(5L);

        assertThatThrownBy(() -> communityPriceService.submit(request, 7L, "127.0.0.1"))
                .isInstanceOf(CommunityLimitException.class)
                .hasMessageContaining("max 5");

        verify(priceEntryRepository, never()).save(any(PriceEntry.class));
        verify(productRepository, never()).findById(anyLong());
    }

    @Test
    void should_submit_community_entry_when_under_daily_quota() {
        PriceEntryRequest request = request();
        Product product = product(1L);
        Market market = market(2L);
        User reporter = user(7L);
        PriceEntryResponse expected = org.mockito.Mockito.mock(PriceEntryResponse.class);

        when(priceEntryRepository.countByCollectorAndSourceSince(
                eq(7L), eq(EntrySource.COMMUNITY), any(Instant.class)
        )).thenReturn(2L);
        when(anomalyDetectionService.isDuplicate(request, 7L)).thenReturn(false);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(marketRepository.findById(2L)).thenReturn(Optional.of(market));
        when(userRepository.findById(7L)).thenReturn(Optional.of(reporter));
        when(anomalyDetectionService.computeConfidenceScore(any(PriceEntry.class))).thenReturn(0.9);
        when(priceEntryRepository.save(any(PriceEntry.class))).thenAnswer(inv -> {
            PriceEntry entry = inv.getArgument(0);
            entry.setId(100L);
            return entry;
        });
        when(priceEntryService.getEntryById(100L)).thenReturn(expected);

        PriceEntryResponse response = communityPriceService.submit(request, 7L, "10.1.1.1");

        assertThat(response).isSameAs(expected);

        ArgumentCaptor<PriceEntry> entryCaptor = ArgumentCaptor.forClass(PriceEntry.class);
        verify(priceEntryRepository).save(entryCaptor.capture());
        PriceEntry saved = entryCaptor.getValue();
        assertThat(saved.getSource()).isEqualTo(EntrySource.COMMUNITY);
        assertThat(saved.getConfidenceScore()).isEqualByComparingTo("0.75");
        assertThat(saved.getCollector()).isEqualTo(reporter);

        verify(auditLogService).log(
                eq(7L),
                eq("COMMUNITY_PRICE_SUBMITTED"),
                eq("price_entries"),
                eq(100L),
                any(String.class),
                eq("10.1.1.1")
        );
    }

    private static PriceEntryRequest request() {
        return new PriceEntryRequest(
                1L,
                2L,
                new BigDecimal("55.00"),
                "kg",
                LocalDate.now(),
                "ok",
                null
        );
    }

    private static Product product(Long id) {
        Product product = new Product();
        product.setId(id);
        product.setName("Riz");
        return product;
    }

    private static Market market(Long id) {
        Market market = new Market();
        market.setId(id);
        market.setName("Madina");
        return market;
    }

    private static User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }
}
