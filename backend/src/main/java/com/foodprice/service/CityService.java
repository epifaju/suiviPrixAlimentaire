// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/CityService.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Logique métier référentiel villes
// ============================================================
package com.foodprice.service;

import com.foodprice.config.CacheConfig;
import com.foodprice.dto.city.CityRequest;
import com.foodprice.dto.city.CityResponse;
import com.foodprice.entity.City;
import com.foodprice.exception.ResourceNotFoundException;
import com.foodprice.mapper.CityMapper;
import com.foodprice.repository.CityRepository;
import com.foodprice.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityRepository cityRepository;
    private final CityMapper cityMapper;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_CITIES, key = "'active'")
    public List<CityResponse> getAllActiveCities() {
        return cityRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(cityMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CityResponse getCityById(Long id) {
        return cityMapper.toResponse(findCityOrThrow(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = CacheConfig.CACHE_CITIES, allEntries = true)
    public CityResponse createCity(CityRequest request, String ipAddress) {
        City city = cityMapper.toEntity(request);
        city.setCountryCode(request.countryCode().trim().toUpperCase());
        City saved = cityRepository.save(city);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "CITY_CREATE",
                "cities",
                saved.getId(),
                "{\"name\":\"" + saved.getName() + "\"}",
                ipAddress
        );

        return cityMapper.toResponse(saved);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = CacheConfig.CACHE_CITIES, allEntries = true)
    public CityResponse updateCity(Long id, CityRequest request, String ipAddress) {
        City city = findCityOrThrow(id);
        cityMapper.updateEntity(request, city);
        if (request.countryCode() != null) {
            city.setCountryCode(request.countryCode().trim().toUpperCase());
        }
        City saved = cityRepository.save(city);

        auditLogService.log(
                SecurityUtils.getCurrentUserId(),
                "CITY_UPDATE",
                "cities",
                saved.getId(),
                "{\"name\":\"" + saved.getName() + "\"}",
                ipAddress
        );

        return cityMapper.toResponse(saved);
    }

    private City findCityOrThrow(Long id) {
        return cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("City not found: " + id, "CITY_NOT_FOUND"));
    }
}
