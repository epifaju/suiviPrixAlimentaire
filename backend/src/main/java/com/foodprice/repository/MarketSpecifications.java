// ============================================================
// Fichier : backend/src/main/java/com/foodprice/repository/MarketSpecifications.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Critères de recherche dynamiques pour les marchés
// ============================================================
package com.foodprice.repository;

import com.foodprice.entity.Market;
import com.foodprice.entity.enums.MarketType;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class MarketSpecifications {

    private MarketSpecifications() {
    }

    public static Specification<Market> withFilters(Long cityId, MarketType marketType, Boolean active) {
        return (root, query, cb) -> {
            if (query != null && !Long.class.equals(query.getResultType())) {
                root.fetch("city", JoinType.INNER);
                query.distinct(true);
            }

            List<Predicate> predicates = new ArrayList<>();
            if (cityId != null) {
                predicates.add(cb.equal(root.get("city").get("id"), cityId));
            }
            if (marketType != null) {
                predicates.add(cb.equal(root.get("marketType"), marketType));
            }
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            return predicates.isEmpty()
                    ? cb.conjunction()
                    : cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
