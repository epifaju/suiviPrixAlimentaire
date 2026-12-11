// ============================================================
// Fichier : backend/src/test/java/com/foodprice/controller/StockShortageControllerSecurityTest.java
// Étape   : P0 – Tests sécurité ruptures (MockMvc + mock service)
// Rôle    : VALIDATOR peut PATCH confirm ; USER interdit
// ============================================================
package com.foodprice.controller;

import com.foodprice.dto.phase2.StockShortageResponse;
import com.foodprice.entity.enums.ShortageStatus;
import com.foodprice.security.JwtAuthenticationFilter;
import com.foodprice.security.PartnerApiKeyFilter;
import com.foodprice.service.StockShortageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = StockShortageController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(StockShortageControllerSecurityTest.MethodSecurityTestConfig.class)
class StockShortageControllerSecurityTest {

    @EnableMethodSecurity
    static class MethodSecurityTestConfig {
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StockShortageService stockShortageService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private PartnerApiKeyFilter partnerApiKeyFilter;

    @Test
    @WithMockUser(roles = "VALIDATOR")
    void should_confirm_shortage_when_validator_role() throws Exception {
        when(stockShortageService.confirm(eq(42L), any(), any()))
                .thenReturn(new StockShortageResponse(
                        42L,
                        1L,
                        "Riz",
                        1L,
                        "Marché Test",
                        "Maputo",
                        ShortageStatus.CONFIRMED,
                        "ok",
                        Instant.parse("2026-05-01T10:00:00Z")
                ));

        mockMvc.perform(patch("/api/v1/stock-shortages/42/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));

        verify(stockShortageService).confirm(eq(42L), any(), any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_return_403_when_user_confirms_shortage() throws Exception {
        mockMvc.perform(patch("/api/v1/stock-shortages/42/confirm"))
                .andExpect(status().isForbidden());
    }
}
