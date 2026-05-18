// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/BasketService.java
// Étape   : 9 – Panier & alertes
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.basket.BasketItemDto;
import com.foodprice.dto.basket.BasketRequest;
import com.foodprice.dto.basket.BasketResponse;
import com.foodprice.dto.price.BasketCompareRequest;
import com.foodprice.dto.price.BasketComparisonResponse;
import com.foodprice.dto.price.BasketItemRequest;
import com.foodprice.entity.Basket;
import com.foodprice.entity.User;
import com.foodprice.exception.BasketAccessDeniedException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.BasketMapper;
import com.foodprice.repository.BasketRepository;
import com.foodprice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BasketService {

    private final BasketRepository basketRepository;
    private final UserRepository userRepository;
    private final BasketMapper basketMapper;
    private final PriceConsultationService priceConsultationService;

    @Transactional(readOnly = true)
    public List<BasketResponse> getUserBaskets(Long userId) {
        return basketRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(basketMapper::toResponse)
                .toList();
    }

    @Transactional
    public BasketResponse createBasket(BasketRequest request, Long userId) {
        User user = loadUser(userId);
        Basket basket = basketRepository.save(basketMapper.newEntity(request, user));
        return basketMapper.toResponse(basket);
    }

    @Transactional
    public BasketResponse updateBasket(Long basketId, BasketRequest request, Long userId) {
        Basket basket = loadOwnedBasket(basketId, userId);
        basketMapper.applyRequest(basket, request);
        return basketMapper.toResponse(basket);
    }

    @Transactional
    public void deleteBasket(Long basketId, Long userId) {
        Basket basket = loadOwnedBasket(basketId, userId);
        basketRepository.delete(basket);
    }

    @Transactional(readOnly = true)
    public BasketComparisonResponse compareBasket(Long basketId, Long cityId, Long userId) {
        Basket basket = loadOwnedBasket(basketId, userId);
        List<BasketItemDto> items = basketMapper.itemsFromJson(basket.getItems());
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Basket has no items");
        }
        List<BasketItemRequest> compareItems = items.stream()
                .map(item -> new BasketItemRequest(item.productId(), item.quantity(), item.unit()))
                .toList();
        return priceConsultationService.getBasketComparison(new BasketCompareRequest(cityId, compareItems));
    }

    private Basket loadOwnedBasket(Long basketId, Long userId) {
        return basketRepository.findByIdAndUserId(basketId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Basket not found: " + basketId, "BASKET_NOT_FOUND"));
    }

    private User loadUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId, "USER_NOT_FOUND"));
    }
}
