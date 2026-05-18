// ============================================================
// Fichier : backend/src/test/java/com/foodprice/controller/ValidationControllerTest.java
// Étape   : 5 – Saisie prix & validation
// Rôle    : Tests d'intégration workflow de validation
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ValidationControllerTest {

    private static final String VALIDATOR_EMAIL = "validator@foodprice.local";
    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void should_approve_pending_entry() throws Exception {
        String token = obtainAccessToken(VALIDATOR_EMAIL);
        long pendingId = findFirstPendingEntryId(token);

        mockMvc.perform(post("/api/v1/admin/validations/" + pendingId + "/approve")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("APPROVED"));
    }

    @Test
    void should_return_422_when_reject_without_note() throws Exception {
        String token = obtainAccessToken(VALIDATOR_EMAIL);
        long pendingId = findFirstPendingEntryId(token);

        mockMvc.perform(post("/api/v1/admin/validations/" + pendingId + "/reject")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_NOTE_REQUIRED"));
    }

    @Test
    void should_correct_entry_with_adjusted_price() throws Exception {
        String token = obtainAccessToken(VALIDATOR_EMAIL);
        long pendingId = findFirstPendingEntryId(token);

        String body = """
                {
                  "action": "CORRECT",
                  "note": "Prix corrigé après vérification terrain",
                  "correctedPrice": 82.50
                }
                """;

        mockMvc.perform(post("/api/v1/admin/validations/" + pendingId + "/correct")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CORRECTED"));
    }

    private long findFirstPendingEntryId(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/admin/validations/pending")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode content = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("content");
        assertThat(content.isArray()).isTrue();
        assertThat(content).isNotEmpty();
        return content.get(0).path("id").asLong();
    }

    private String obtainAccessToken(String email) throws Exception {
        LoginRequest request = new LoginRequest(email, PASSWORD);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String token = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("accessToken")
                .asText();
        assertThat(token).isNotBlank();
        return token;
    }
}
