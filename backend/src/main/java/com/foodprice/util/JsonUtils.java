// ============================================================
// Fichier : backend/src/main/java/com/foodprice/util/JsonUtils.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Sérialisation JSON pour champs JSONB
// ============================================================
package com.foodprice.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtils() {
    }

    public static String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Unable to serialize JSON", ex);
        }
    }

    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Unable to deserialize JSON", ex);
        }
    }

    public static List<com.foodprice.dto.product.VariantDto> variantsFromJson(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        List<com.foodprice.dto.product.VariantDto> variants = fromJson(
                json,
                new TypeReference<List<com.foodprice.dto.product.VariantDto>>() {
                }
        );
        return variants != null ? variants : Collections.emptyList();
    }

    public static Map<String, String> scheduleFromJson(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        Map<String, String> schedule = fromJson(json, new TypeReference<Map<String, String>>() {
        });
        return schedule != null ? schedule : Collections.emptyMap();
    }
}
