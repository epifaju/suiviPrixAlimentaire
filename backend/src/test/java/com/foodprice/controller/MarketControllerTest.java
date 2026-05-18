// ============================================================
// Fichier : backend/src/test/java/com/foodprice/controller/MarketControllerTest.java
// Étape   : 4 – Produits, Marchés & Villes
// Rôle    : Tests d'intégration MockMvc des endpoints marchés
// ============================================================
package com.foodprice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodprice.dto.auth.LoginRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MarketControllerTest {

    private static final String ADMIN_EMAIL = "admin@foodprice.local";
    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void should_return_paginated_markets() throws Exception {
        mockMvc.perform(get("/api/v1/markets")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.total").value(greaterThanOrEqualTo(5)));
    }

    @Test
    void should_filter_markets_by_city_id() throws Exception {
        MvcResult listResult = mockMvc.perform(get("/api/v1/markets")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode markets = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .path("data").path("content");
        long cityId = markets.get(0).path("city").path("id").asLong();

        mockMvc.perform(get("/api/v1/markets")
                        .param("cityId", String.valueOf(cityId))
                        .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].city.id").value(cityId));
    }

    @Test
    void should_filter_markets_by_type() throws Exception {
        mockMvc.perform(get("/api/v1/markets")
                        .param("type", "WHOLESALE")
                        .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].marketType").value("WHOLESALE"));
    }

    @Test
    void should_return_nearby_markets_using_haversine() throws Exception {
        mockMvc.perform(get("/api/v1/markets/nearby")
                        .param("lat", "11.858800")
                        .param("lng", "-15.587500")
                        .param("radiusKm", "10")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("Mercado de Bandim"));
    }

    @Test
    void should_return_market_detail_with_price_count() throws Exception {
        MvcResult listResult = mockMvc.perform(get("/api/v1/markets")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andReturn();
        long marketId = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .path("data").path("content").get(0).path("id").asLong();

        mockMvc.perform(get("/api/v1/markets/" + marketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value((int) marketId))
                .andExpect(jsonPath("$.data.priceCount").exists());
    }

    @Test
    void should_create_market_when_admin() throws Exception {
        String token = obtainAccessToken(ADMIN_EMAIL);
        long bissauCityId = cityIdByName("Bissau");

        String body = """
                {
                  "name": "Marché Test",
                  "cityId": %d,
                  "address": "Adresse test",
                  "lat": 11.870000,
                  "lng": -15.590000,
                  "marketType": "DAILY",
                  "schedule": {"lun": "08:00-18:00"},
                  "isActive": true
                }
                """.formatted(bissauCityId);

        mockMvc.perform(post("/api/v1/admin/markets")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Marché Test"));
    }

    private long cityIdByName(String name) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/cities"))
                .andExpect(status().isOk())
                .andReturn();
        for (JsonNode city : objectMapper.readTree(result.getResponse().getContentAsString()).path("data")) {
            if (name.equals(city.path("name").asText())) {
                return city.path("id").asLong();
            }
        }
        throw new IllegalStateException("City not found: " + name);
    }

    private String obtainAccessToken(String email) throws Exception {
        LoginRequest request = new LoginRequest(email, PASSWORD);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String token = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
        assertThat(token).isNotBlank();
        return token;
    }
}
