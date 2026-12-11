package com.foodprice.service;

import com.foodprice.dto.price.MarketPriceDto;
import com.foodprice.dto.phase2.PartnerPriceRowDto;
import com.foodprice.entity.Product;
import com.foodprice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PartnerExportService {

    private final ProductRepository productRepository;
    private final PriceConsultationService priceConsultationService;

    @Transactional(readOnly = true)
    public List<PartnerPriceRowDto> exportTodayPrices(Long cityId) {
        List<Product> products = productRepository.findAllActiveWithPricesToday(LocalDate.now());
        List<PartnerPriceRowDto> rows = new ArrayList<>();
        for (Product product : products) {
            List<MarketPriceDto> prices = priceConsultationService.getPricesToday(product.getId(), cityId);
            for (MarketPriceDto mp : prices) {
                rows.add(new PartnerPriceRowDto(
                        product.getId(),
                        product.getName(),
                        mp.marketId(),
                        mp.marketName(),
                        mp.cityName(),
                        mp.avgPrice(),
                        mp.unit(),
                        mp.priceDate(),
                        mp.confidenceScore()
                ));
            }
        }
        return rows;
    }
}
