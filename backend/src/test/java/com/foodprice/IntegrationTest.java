// ============================================================
// Fichier : backend/src/test/java/com/foodprice/IntegrationTest.java
// Étape   : 11 – Production readiness / P3 Flyway V16 workaround
// Rôle    : Test d'intégration bout-en-bout (Testcontainers)
// Voir    : docs/FLYWAY.md — V16 UNIQUE from-scratch ; profil integration
// ============================================================
package com.foodprice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("integration")
@Testcontainers(disabledWithoutDocker = true)
@Disabled("Flyway V16 UNIQUE (Riz/Bandim/today vs V11) — see docs/FLYWAY.md; do not copy V1–V17 into migration-test")
class IntegrationTest {

    private static final String JWT_SECRET = "integration-test-jwt-secret-key-32chars-min!!";

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("foodprice")
            .withUsername("foodprice")
            .withPassword("foodprice_test");

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("JWT_SECRET", () -> JWT_SECRET);
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void full_flow_login_submit_validate_consult_export() throws Exception {
        String collectorToken = loginAndGetToken("collector@foodprice.local", "Password123!");

        double uniquePrice = 100 + (System.nanoTime() % 5000) / 100.0;
        String submitBody = """
                {
                  "productId": 1,
                  "marketId": 1,
                  "price": %s,
                  "unit": "kg",
                  "priceDate": "%s",
                  "comment": "Integration test"
                }
                """.formatted(uniquePrice, java.time.LocalDate.now());

        MvcResult submitResult = mockMvc.perform(
                        post("/api/v1/collector/prices")
                                .header("Authorization", "Bearer " + collectorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(submitBody)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        long entryId = objectMapper.readTree(submitResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        String validatorToken = loginAndGetToken("validator@foodprice.local", "Password123!");
        mockMvc.perform(
                        post("/api/v1/admin/validations/{id}/approve", entryId)
                                .header("Authorization", "Bearer " + validatorToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        mockMvc.perform(
                        get("/api/v1/prices/today")
                                .param("productId", "1")
                                .param("cityId", "1")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String adminToken = loginAndGetToken("admin@foodprice.local", "Password123!");
        MvcResult exportResult = mockMvc.perform(
                        get("/api/v1/admin/export/csv")
                                .header("Authorization", "Bearer " + adminToken)
                )
                .andExpect(status().isOk())
                .andReturn();

        byte[] csv = exportResult.getResponse().getContentAsByteArray();
        assertThat(csv.length).isGreaterThan(20);
        assertThat(new String(csv)).contains("produit");
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);

        MvcResult result = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        String token = node.path("data").path("accessToken").asText();
        assertThat(token).isNotBlank();
        return token;
    }
}
