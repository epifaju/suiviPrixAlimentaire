// ============================================================
// Fichier : backend/src/main/java/com/foodprice/entity/PriceValidation.java
// Étape   : 2 – Schéma base de données
// Rôle    : Entity JPA – table price_validations
// ============================================================
package com.foodprice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "price_validations")
@Getter
@Setter
@NoArgsConstructor
public class PriceValidation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry_id", nullable = false)
    private PriceEntry entry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validator_id", nullable = false)
    private User validator;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(columnDefinition = "text")
    private String note;

    @Column(name = "original_price", precision = 12, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "corrected_price", precision = 12, scale = 2)
    private BigDecimal correctedPrice;

    @Column(name = "validated_at", nullable = false)
    private Instant validatedAt = Instant.now();
}
