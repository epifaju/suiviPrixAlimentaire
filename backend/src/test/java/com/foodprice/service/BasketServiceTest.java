// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/BasketServiceTest.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.basket.BasketItemDto;
import com.foodprice.dto.basket.BasketRequest;
import com.foodprice.dto.basket.BasketResponse;
import com.foodprice.dto.price.BasketCompareRequest;
import com.foodprice.dto.price.BasketComparisonResponse;
import com.foodprice.dto.price.BasketItemRequest;
import com.foodprice.dto.price.MarketBasketDto;
import com.foodprice.dto.price.MarketRefDto;
import com.foodprice.entity.Basket;
import com.foodprice.entity.User;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.BasketMapper;
import com.foodprice.repository.BasketRepository;
import com.foodprice.repository.UserRepository;
import com.foodprice.util.JsonUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BasketServiceTest {

    @Mock
    private BasketRepository basketRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BasketMapper basketMapper;
    @Mock
    private PriceConsultationService priceConsultationService;

    @InjectMocks
    private BasketService basketService;

    @Test
    void should_create_update_and_delete_basket() {
        User user = user(1L);
        BasketItemDto item = new BasketItemDto(1L, "Riz", BigDecimal.ONE, "kg");
        BasketRequest request = new BasketRequest("Courses", List.of(item));
        Basket basket = basket(10L, user, "Courses");
        BasketResponse response = new BasketResponse(10L, "Courses", 1L, List.of(item), Instant.now(), Instant.now());

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(basketMapper.newEntity(request, user)).thenReturn(basket);
        when(basketRepository.save(basket)).thenReturn(basket);
        when(basketMapper.toResponse(basket)).thenReturn(response);
        when(basketRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(basket));

        BasketResponse created = basketService.createBasket(request, 1L);
        assertThat(created.name()).isEqualTo("Courses");

        when(basketMapper.toResponse(basket)).thenReturn(response);
        BasketResponse updated = basketService.updateBasket(10L, request, 1L);
        assertThat(updated.id()).isEqualTo(10L);
        verify(basketMapper).applyRequest(basket, request);

        basketService.deleteBasket(10L, 1L);
        verify(basketRepository).delete(basket);
    }

    @Test
    void should_compare_basket_across_markets() {
        User user = user(1L);
        BasketItemDto item1 = new BasketItemDto(1L, "Riz", BigDecimal.valueOf(2), "kg");
        BasketItemDto item2 = new BasketItemDto(2L, "Huile", BigDecimal.ONE, "L");
        Basket basket = basket(5L, user, "Panier");
        basket.setItems(JsonUtils.toJson(List.of(item1, item2)));

        MarketBasketDto marketA = new MarketBasketDto(
                new MarketRefDto(1L, "Marché A", "DAILY", "Maputo"),
                BigDecimal.valueOf(120),
                List.of(),
                0
        );
        MarketBasketDto marketB = new MarketBasketDto(
                new MarketRefDto(2L, "Marché B", "DAILY", "Maputo"),
                BigDecimal.valueOf(95),
                List.of(),
                0
        );
        BasketComparisonResponse comparison = new BasketComparisonResponse(
                1L, LocalDate.now(), List.of(marketA, marketB, marketA), List.of()
        );

        when(basketRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(basket));
        when(basketMapper.itemsFromJson(basket.getItems())).thenReturn(List.of(item1, item2));
        when(priceConsultationService.getBasketComparison(any(BasketCompareRequest.class))).thenReturn(comparison);

        BasketComparisonResponse result = basketService.compareBasket(5L, 1L, 1L);

        assertThat(result.markets()).hasSize(3);
        var captor = org.mockito.ArgumentCaptor.forClass(BasketCompareRequest.class);
        verify(priceConsultationService).getBasketComparison(captor.capture());
        assertThat(captor.getValue().cityId()).isEqualTo(1L);
        assertThat(captor.getValue().items()).hasSize(2);
    }

    @Test
    void should_throw_when_basket_not_owned() {
        when(basketRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> basketService.deleteBasket(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setEmail("user@test.local");
        user.setRole(UserRole.USER);
        return user;
    }

    private static Basket basket(Long id, User user, String name) {
        Basket basket = new Basket();
        basket.setId(id);
        basket.setUser(user);
        basket.setName(name);
        basket.setItems("[]");
        basket.setCreatedAt(Instant.now());
        basket.setUpdatedAt(Instant.now());
        return basket;
    }
}
