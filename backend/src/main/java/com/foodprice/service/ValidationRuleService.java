// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/ValidationRuleService.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Administration des règles de validation
// ============================================================
package com.foodprice.service;

import com.foodprice.dto.price.ValidationRuleRequest;
import com.foodprice.dto.price.ValidationRuleResponse;
import com.foodprice.entity.Product;
import com.foodprice.entity.User;
import com.foodprice.entity.ValidationRule;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.ValidationRuleMapper;
import com.foodprice.repository.ProductRepository;
import com.foodprice.repository.UserRepository;
import com.foodprice.repository.ValidationRuleRepository;
import com.foodprice.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ValidationRuleService {

    private final ValidationRuleRepository validationRuleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ValidationRuleMapper validationRuleMapper;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<ValidationRuleResponse> getAllRules() {
        return validationRuleRepository.findAll().stream()
                .map(validationRuleMapper::toResponse)
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ValidationRuleResponse createRule(ValidationRuleRequest request, String ipAddress) {
        ValidationRule rule = validationRuleMapper.toEntity(request);
        attachProduct(rule, request.productId());

        Long adminId = SecurityUtils.getCurrentUserId();
        if (adminId != null) {
            User admin = userRepository.getReferenceById(adminId);
            rule.setCreatedBy(admin);
        }

        ValidationRule saved = validationRuleRepository.save(rule);

        auditLogService.log(
                adminId,
                "CREATE",
                "validation_rules",
                saved.getId(),
                "{\"ruleType\":\"" + saved.getRuleType() + "\"}",
                ipAddress
        );

        return validationRuleMapper.toResponse(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ValidationRuleResponse updateRule(Long id, ValidationRuleRequest request, String ipAddress) {
        ValidationRule rule = validationRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Validation rule not found: " + id, "RULE_NOT_FOUND"));

        validationRuleMapper.updateEntity(request, rule);
        attachProduct(rule, request.productId());

        ValidationRule saved = validationRuleRepository.save(rule);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "UPDATE",
                "validation_rules",
                saved.getId(),
                null,
                ipAddress
        );

        return validationRuleMapper.toResponse(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivateRule(Long id, String ipAddress) {
        ValidationRule rule = validationRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Validation rule not found: " + id, "RULE_NOT_FOUND"));

        rule.setActive(false);
        validationRuleRepository.save(rule);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "DEACTIVATE",
                "validation_rules",
                id,
                null,
                ipAddress
        );
    }

    private void attachProduct(ValidationRule rule, Long productId) {
        if (productId == null) {
            rule.setProduct(null);
            return;
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId, "PRODUCT_NOT_FOUND"));
        rule.setProduct(product);
    }
}
