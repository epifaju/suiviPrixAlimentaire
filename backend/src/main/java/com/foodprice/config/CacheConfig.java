// ============================================================
// Fichier : backend/src/main/java/com/foodprice/config/CacheConfig.java
// Étape   : 1 – Initialisation projet
// Rôle    : Configuration Caffeine (caches et TTLs)
// ============================================================
package com.foodprice.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    public static final String CACHE_PRODUCTS = "products";
    public static final String CACHE_PRODUCT_CATEGORIES = "product-categories";
    public static final String CACHE_MARKETS = "markets";
    public static final String CACHE_CITIES = "cities";
    public static final String CACHE_PRICES_TODAY = "prices-today";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                CACHE_PRODUCTS,
                CACHE_PRODUCT_CATEGORIES,
                CACHE_MARKETS,
                CACHE_CITIES,
                CACHE_PRICES_TODAY
        );

        cacheManager.setCaffeine(defaultCaffeineBuilder());
        cacheManager.registerCustomCache(CACHE_PRODUCTS,
                Caffeine.newBuilder().expireAfterWrite(1, TimeUnit.HOURS).maximumSize(500).build());
        cacheManager.registerCustomCache(CACHE_PRODUCT_CATEGORIES,
                Caffeine.newBuilder().expireAfterWrite(1, TimeUnit.HOURS).maximumSize(100).build());
        cacheManager.registerCustomCache(CACHE_MARKETS,
                Caffeine.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).maximumSize(1000).build());
        cacheManager.registerCustomCache(CACHE_CITIES,
                Caffeine.newBuilder().expireAfterWrite(1, TimeUnit.HOURS).maximumSize(200).build());
        cacheManager.registerCustomCache(CACHE_PRICES_TODAY,
                Caffeine.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).maximumSize(2000).build());

        return cacheManager;
    }

    private Caffeine<Object, Object> defaultCaffeineBuilder() {
        return Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(1000);
    }
}
