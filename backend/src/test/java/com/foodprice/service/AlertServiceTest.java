// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/AlertServiceTest.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.alert.AlertRequest;
import com.foodprice.dto.alert.AlertResponse;
import com.foodprice.entity.Alert;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.ThresholdType;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.mapper.AlertMapper;
import com.foodprice.repository.AlertNotificationRepository;
import com.foodprice.repository.AlertRepository;
import com.foodprice.repository.CityRepository;
import com.foodprice.repository.MarketRepository;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.UserRepository;
import com.foodprice.repository.alert.AlertPriceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;
    @Mock
    private AlertNotificationRepository alertNotificationRepository;
    @Mock
    private AlertPriceRepository alertPriceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private MarketRepository marketRepository;
    @Mock
    private CityRepository cityRepository;
    @Mock
    private AlertMapper alertMapper;
    @Mock
    private WebPushService webPushService;

    @InjectMocks
    private AlertService alertService;

    @Test
    void should_create_alert() {
        User user = user(1L);
        Product product = product(10L);
        AlertRequest request = new AlertRequest(10L, null, 1L, ThresholdType.ABOVE, BigDecimal.valueOf(50), "PUSH", null);
        Alert alert = new Alert();
        alert.setId(5L);
        AlertResponse response = new AlertResponse(5L, null, null, null, ThresholdType.ABOVE, BigDecimal.valueOf(50), "PUSH", true, null, null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(cityRepository.findById(1L)).thenReturn(Optional.of(new com.foodprice.entity.City()));
        when(alertMapper.newEntity(eq(request), eq(user), eq(product), isNull(), any())).thenReturn(alert);
        when(alertRepository.save(alert)).thenReturn(alert);
        when(alertMapper.toResponse(alert)).thenReturn(response);

        AlertResponse created = alertService.createAlert(request, 1L);
        assertThat(created.id()).isEqualTo(5L);
    }

    @Test
    void should_trigger_above_threshold() {
        Alert alert = activeAlert(ThresholdType.ABOVE, BigDecimal.valueOf(40));
        when(alertRepository.findAllActiveWithRelations()).thenReturn(List.of(alert));
        when(alertPriceRepository.findAvgPriceForAlert(eq(10L), isNull(), isNull(), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(55));

        alertService.processAlerts(LocalDate.now());

        verify(alertNotificationRepository).save(any());
        verify(webPushService).sendNotification(eq(1L), any(), any(), any());
    }

    @Test
    void should_not_trigger_below_when_price_above_threshold() {
        Alert alert = activeAlert(ThresholdType.BELOW, BigDecimal.valueOf(60));
        when(alertRepository.findAllActiveWithRelations()).thenReturn(List.of(alert));
        when(alertPriceRepository.findAvgPriceForAlert(eq(10L), isNull(), isNull(), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(75));

        alertService.processAlerts(LocalDate.now());

        verify(alertNotificationRepository, never()).save(any());
    }

    @Test
    void should_trigger_below_threshold() {
        Alert alert = activeAlert(ThresholdType.BELOW, BigDecimal.valueOf(60));
        when(alertRepository.findAllActiveWithRelations()).thenReturn(List.of(alert));
        when(alertPriceRepository.findAvgPriceForAlert(eq(10L), isNull(), isNull(), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(45));

        alertService.processAlerts(LocalDate.now());

        verify(alertNotificationRepository).save(any());
    }

    @Test
    void should_trigger_variation_pct_threshold() {
        Alert alert = activeAlert(ThresholdType.VARIATION_PCT, BigDecimal.valueOf(10));
        LocalDate today = LocalDate.now();
        when(alertRepository.findAllActiveWithRelations()).thenReturn(List.of(alert));
        when(alertPriceRepository.findAvgPriceForAlert(eq(10L), isNull(), isNull(), eq(today)))
                .thenReturn(BigDecimal.valueOf(110));
        when(alertPriceRepository.findAvgPriceOverPeriod(eq(10L), isNull(), isNull(), any(), any()))
                .thenReturn(BigDecimal.valueOf(100));

        alertService.processAlerts(today);

        ArgumentCaptor<com.foodprice.entity.AlertNotification> captor =
                ArgumentCaptor.forClass(com.foodprice.entity.AlertNotification.class);
        verify(alertNotificationRepository).save(captor.capture());
        assertThat(captor.getValue().getPriceValue()).isEqualByComparingTo(BigDecimal.valueOf(110));
    }

    private static User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setEmail("u@test.local");
        user.setRole(UserRole.USER);
        return user;
    }

    private static Product product(Long id) {
        Product product = new Product();
        product.setId(id);
        product.setName("Riz");
        product.setCategory("Céréales");
        product.setDefaultUnit("kg");
        return product;
    }

    private static Alert activeAlert(ThresholdType type, BigDecimal threshold) {
        Alert alert = new Alert();
        alert.setId(1L);
        alert.setUser(user(1L));
        alert.setProduct(product(10L));
        alert.setThresholdType(type);
        alert.setThresholdValue(threshold);
        alert.setChannel("PUSH");
        alert.setActive(true);
        return alert;
    }
}
