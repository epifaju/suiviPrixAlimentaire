package com.foodprice.repository;

import com.foodprice.entity.StockShortageReport;
import com.foodprice.entity.enums.ShortageStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockShortageRepository extends JpaRepository<StockShortageReport, Long> {

    @EntityGraph(attributePaths = {"product", "market", "market.city", "reporter"})
    List<StockShortageReport> findByStatusOrderByReportedAtDesc(ShortageStatus status);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "reporter"})
    List<StockShortageReport> findByMarket_IdAndStatusOrderByReportedAtDesc(Long marketId, ShortageStatus status);

    @EntityGraph(attributePaths = {"product", "market", "market.city", "reporter"})
    List<StockShortageReport> findByMarket_City_IdAndStatusOrderByReportedAtDesc(Long cityId, ShortageStatus status);
}
