// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/ProductServiceTest.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Tests unitaires ProductService
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.product.CategoryOptionDto;
import com.foodprice.dto.product.ProductRequest;
import com.foodprice.dto.product.ProductResponse;
import com.foodprice.repository.CategoryProjection;
import com.foodprice.dto.product.VariantDto;
import com.foodprice.entity.Product;
import com.foodprice.exception.BusinessException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.ProductMapper;
import com.foodprice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private ProductService productService;

    @Test
    void should_return_paginated_products_when_searching() {
        Pageable pageable = PageRequest.of(0, 10);
        Product product = buildProduct(1L, "Riz", true);
        ProductResponse response = buildResponse(1L, "Riz", true);

        when(productRepository.findAllFiltered(null, true, "riz", pageable))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));
        when(productMapper.toResponse(product)).thenReturn(response);

        Page<ProductResponse> result = productService.getAllProducts(null, "riz", true, pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().getFirst().name()).isEqualTo("Riz");
    }

    @Test
    void should_return_product_by_id() {
        Product product = buildProduct(2L, "Tomate", true);
        ProductResponse response = buildResponse(2L, "Tomate", true);

        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(response);

        ProductResponse result = productService.getProductById(2L);

        assertThat(result.id()).isEqualTo(2L);
        assertThat(result.name()).isEqualTo("Tomate");
    }

    @Test
    void should_throw_when_product_not_found() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void should_create_product() {
        ProductRequest request = new ProductRequest(
                "Haricots",
                "Feijão",
                "Légumineuses",
                "Leguminosas",
                "kg",
                "Haricots secs",
                "Feijão vermelho seco",
                null,
                List.of(new VariantDto("Sac 1kg", "kg", BigDecimal.ONE)),
                true
        );
        Product entity = buildProduct(null, "Haricots", true);
        Product saved = buildProduct(5L, "Haricots", true);
        ProductResponse response = buildResponse(5L, "Haricots", true);

        when(productMapper.toEntity(request)).thenReturn(entity);
        when(productRepository.save(entity)).thenReturn(saved);
        when(productMapper.toResponse(saved)).thenReturn(response);

        ProductResponse result = productService.createProduct(request, "127.0.0.1");

        assertThat(result.id()).isEqualTo(5L);
        verify(auditLogService).log(eq(null), eq("CREATE"), eq("products"), eq(5L), any(), eq("127.0.0.1"));
    }

    @Test
    void should_update_product() {
        ProductRequest request = new ProductRequest(
                "Riz premium",
                "Arroz premium",
                "Céréales",
                "Cereais",
                "kg",
                null,
                null,
                null,
                List.of(),
                true
        );
        Product existing = buildProduct(1L, "Riz", true);
        Product saved = buildProduct(1L, "Riz premium", true);
        ProductResponse response = buildResponse(1L, "Riz premium", true);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(saved);
        when(productMapper.toResponse(saved)).thenReturn(response);

        ProductResponse result = productService.updateProduct(1L, request, "127.0.0.1");

        assertThat(result.name()).isEqualTo("Riz premium");
        verify(productMapper).updateEntity(request, existing);
    }

    @Test
    void should_soft_delete_product() {
        Product existing = buildProduct(3L, "Sel", true);
        when(productRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        productService.deactivateProduct(3L, "127.0.0.1");

        assertThat(existing.getActive()).isFalse();
        verify(auditLogService).log(eq(null), eq("DEACTIVATE"), eq("products"), eq(3L), eq(null), eq("127.0.0.1"));
    }

    @Test
    void should_reject_invalid_product_image_url_on_create() {
        ProductRequest request = new ProductRequest(
                "Haricots",
                null,
                "Légumineuses",
                null,
                "kg",
                null,
                null,
                "https://cdn.example.com/img.jpg",
                List.of(),
                true
        );

        assertThatThrownBy(() -> productService.createProduct(request, "127.0.0.1"))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", "PRODUCT_IMAGE_URL_INVALID");
        verify(productRepository, never()).save(any());
    }

    @Test
    void should_return_distinct_categories() {
        CategoryProjection cereals = org.mockito.Mockito.mock(CategoryProjection.class);
        when(cereals.getCategory()).thenReturn("Céréales");
        when(cereals.getCategoryPt()).thenReturn("Cereais");
        CategoryProjection vegetables = org.mockito.Mockito.mock(CategoryProjection.class);
        when(vegetables.getCategory()).thenReturn("Légumes");
        when(vegetables.getCategoryPt()).thenReturn("Legumes");
        when(productRepository.findDistinctActiveCategories()).thenReturn(List.of(cereals, vegetables));

        List<CategoryOptionDto> categories = productService.getCategories();

        assertThat(categories).extracting(CategoryOptionDto::value).containsExactly("Céréales", "Légumes");
        assertThat(categories.getFirst().labelPt()).isEqualTo("Cereais");
        verify(productRepository, never()).findAll(any(Pageable.class));
    }

    private Product buildProduct(Long id, String name, boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setCategory("Céréales");
        product.setDefaultUnit("kg");
        product.setVariants("[]");
        product.setActive(active);
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());
        return product;
    }

    private ProductResponse buildResponse(Long id, String name, boolean active) {
        return new ProductResponse(
                id,
                name,
                null,
                "Céréales",
                "Cereais",
                "kg",
                List.of(),
                null,
                null,
                null,
                active,
                Instant.now()
        );
    }
}
