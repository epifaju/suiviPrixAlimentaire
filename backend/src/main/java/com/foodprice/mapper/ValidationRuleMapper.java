// ============================================================
// Fichier : backend/src/main/java/com/foodprice/mapper/ValidationRuleMapper.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Mapping Entity ValidationRule ↔ DTO
// ============================================================
package com.foodprice.mapper;

import com.foodprice.dto.price.ValidationRuleRequest;
import com.foodprice.dto.price.ValidationRuleResponse;
import com.foodprice.entity.Product;
import com.foodprice.entity.ValidationRule;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ValidationRuleMapper {

    @Mapping(target = "productId", expression = "java(rule.getProduct() != null ? rule.getProduct().getId() : null)")
    @Mapping(target = "productName", expression = "java(rule.getProduct() != null ? rule.getProduct().getName() : null)")
    @Mapping(target = "isActive", source = "active")
    ValidationRuleResponse toResponse(ValidationRule rule);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : true)")
    @Mapping(target = "createdAt", ignore = true)
    ValidationRule toEntity(ValidationRuleRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "active", expression = "java(request.isActive() != null ? request.isActive() : rule.getActive())")
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(ValidationRuleRequest request, @MappingTarget ValidationRule rule);

    default Product mapProduct(Long productId) {
        if (productId == null) {
            return null;
        }
        Product product = new Product();
        product.setId(productId);
        return product;
    }
}
