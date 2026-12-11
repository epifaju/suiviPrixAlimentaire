// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/ProductMapper.java
// Étape   : 4 – Produits, Marchés & Villes (+ imageUrl V18, exception NON_REGRESSION)
// Rôle    : Mapping Entity Product ↔ DTO
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.product.ProductRequest;
import com.foodprice.dto.product.ProductResponse;
import com.foodprice.entity.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "variants", expression = "java(com.foodprice.util.JsonUtils.variantsFromJson(product.getVariants()))")
    @Mapping(target = "isActive", source = "active")
    ProductResponse toResponse(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "variants", expression = "java(com.foodprice.util.JsonUtils.toJson(request.variants() != null ? request.variants() : java.util.List.of()))")
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : true)")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntity(ProductRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "variants", expression = "java(request.variants() != null ? com.foodprice.util.JsonUtils.toJson(request.variants()) : product.getVariants())")
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : product.getActive())")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(ProductRequest request, @MappingTarget Product product);
}
