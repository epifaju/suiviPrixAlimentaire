// ============================================================
// Fichier : backend/src/main/java/com/foodprice/entity/Product.java
// Étape   : 2 – Schéma base de données (+ imageUrl V18, exception NON_REGRESSION)
// Rôle    : Entity JPA – table products
// ============================================================
package com.foodprice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "name_pt")
    private String namePt;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(name = "category_pt", length = 100)
    private String categoryPt;

    @Column(name = "default_unit", nullable = false, length = 50)
    private String defaultUnit;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String variants = "[]";

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "description_pt", columnDefinition = "text")
    private String descriptionPt;

    /** URL relative de l'image catalogue (ex. /uploads/products/2026/12/uuid.jpg). Nullable. */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
