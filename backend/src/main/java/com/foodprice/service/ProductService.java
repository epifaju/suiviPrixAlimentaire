// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/ProductService.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Logique métier catalogue produits
// ============================================================
package com.foodprice.service;

import com.foodprice.config.CacheConfig;
import com.foodprice.dto.product.CategoryOptionDto;
import com.foodprice.dto.product.ProductRequest;
import com.foodprice.dto.product.ProductResponse;
import com.foodprice.entity.Product;
import com.foodprice.exception.BusinessException;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.ProductMapper;
import com.foodprice.repository.ProductRepository;
import com.foodprice.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ProductService {

    static final String PRODUCT_IMAGE_URL_PREFIX = "/uploads/products/";

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(
            String category,
            String search,
            Boolean active,
            Pageable pageable
    ) {
        String keyword = StringUtils.hasText(search) ? search.trim() : null;
        String categoryFilter = StringUtils.hasText(category) ? category.trim() : null;

        Page<Product> page = keyword == null
                ? productRepository.findAllWithoutKeyword(categoryFilter, active, pageable)
                : productRepository.findAllFiltered(categoryFilter, active, keyword, pageable);
        return page.map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_PRODUCTS, key = "#id")
    public ProductResponse getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_PRODUCT_CATEGORIES, key = "'all'")
    public List<CategoryOptionDto> getCategories() {
        return productRepository.findDistinctActiveCategories().stream()
                .map(row -> new CategoryOptionDto(
                        row.getCategory(),
                        row.getCategory(),
                        row.getCategoryPt() != null ? row.getCategoryPt() : row.getCategory()
                ))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = CacheConfig.CACHE_PRODUCT_CATEGORIES, allEntries = true)
    public ProductResponse createProduct(ProductRequest request, String ipAddress) {
        validateProductImageUrl(request.imageUrl());
        Product product = productMapper.toEntity(request);
        Product saved = productRepository.save(product);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "CREATE",
                "products",
                saved.getId(),
                "{\"name\":\"" + saved.getName() + "\"}",
                ipAddress
        );

        return productMapper.toResponse(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.CACHE_PRODUCTS, key = "#id"),
            @CacheEvict(value = CacheConfig.CACHE_PRODUCT_CATEGORIES, allEntries = true)
    })
    public ProductResponse updateProduct(Long id, ProductRequest request, String ipAddress) {
        validateProductImageUrl(request.imageUrl());
        Product product = findProductOrThrow(id);
        productMapper.updateEntity(request, product);
        Product saved = productRepository.save(product);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "UPDATE",
                "products",
                saved.getId(),
                "{\"name\":\"" + saved.getName() + "\"}",
                ipAddress
        );

        return productMapper.toResponse(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.CACHE_PRODUCTS, key = "#id"),
            @CacheEvict(value = CacheConfig.CACHE_PRODUCT_CATEGORIES, allEntries = true)
    })
    public void deactivateProduct(Long id, String ipAddress) {
        Product product = findProductOrThrow(id);
        product.setActive(false);
        productRepository.save(product);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "DEACTIVATE",
                "products",
                id,
                null,
                ipAddress
        );
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id, "PRODUCT_NOT_FOUND"));
    }

    /**
     * Si {@code imageUrl} est non null, doit commencer par {@code /uploads/products/}.
     */
    private static final Pattern PRODUCT_IMAGE_URL_PATTERN = Pattern.compile(
            "^/uploads/products/\\d{4}/\\d{2}/[0-9a-fA-F-]{36}\\.(jpg|jpeg|png|webp)$"
    );

    private void validateProductImageUrl(String imageUrl) {
        if (imageUrl == null) {
            return;
        }
        if (imageUrl.contains("..") || imageUrl.contains("\\") || imageUrl.indexOf('\0') >= 0) {
            throw new BusinessException(
                    "Product imageUrl contains illegal path segments",
                    "PRODUCT_IMAGE_URL_INVALID"
            );
        }
        if (!PRODUCT_IMAGE_URL_PATTERN.matcher(imageUrl).matches()) {
            throw new BusinessException(
                    "Product imageUrl must match /uploads/products/YYYY/MM/<uuid>.(jpg|png|webp)",
                    "PRODUCT_IMAGE_URL_INVALID"
            );
        }
    }
}
