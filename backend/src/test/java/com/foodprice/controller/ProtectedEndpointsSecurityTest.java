// ============================================================
// Fichier : backend/src/test/java/com/foodprice/controller/ProtectedEndpointsSecurityTest.java
// Étape   : P0 – Tests sécurité endpoints
// Rôle    : 401 anonyme / 403 USER / partner sans clé (MockMvc + SecurityConfig)
// ============================================================
package com.foodprice.controller;

import com.foodprice.config.PartnerApiProperties;
import com.foodprice.config.SecurityConfig;
import com.foodprice.security.JwtAuthenticationFilter;
import com.foodprice.security.PartnerApiKeyFilter;
import com.foodprice.service.CollectorAssignmentService;
import com.foodprice.service.CommunityPriceService;
import com.foodprice.service.FileStorageService;
import com.foodprice.service.PartnerExportService;
import com.foodprice.service.PriceEntryService;
import com.foodprice.service.StockShortageService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ValidationController.class,
        CollectorController.class,
        UploadController.class,
        CommunityController.class,
        StockShortageController.class,
        PartnerController.class
})
@Import({SecurityConfig.class, PartnerApiKeyFilter.class})
@EnableConfigurationProperties(PartnerApiProperties.class)
class ProtectedEndpointsSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private PriceEntryService priceEntryService;

    @MockBean
    private CollectorAssignmentService assignmentService;

    @MockBean
    private FileStorageService fileStorageService;

    @MockBean
    private CommunityPriceService communityPriceService;

    @MockBean
    private StockShortageService stockShortageService;

    @MockBean
    private PartnerExportService partnerExportService;

    @BeforeEach
    void jwtFilterPassesThrough() throws Exception {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_return_403_when_user_accesses_pending_validations() throws Exception {
        mockMvc.perform(get("/api/v1/admin/validations/pending")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_return_403_when_user_posts_collector_prices() throws Exception {
        // Avoid @Valid rejecting the body before @PreAuthorize (priceDate window = last 3 days)
        String body = """
                {
                  "productId": 1,
                  "marketId": 1,
                  "price": 12.50,
                  "unit": "kg",
                  "priceDate": "%s",
                  "comment": "USER must not submit as collector"
                }
                """.formatted(java.time.LocalDate.now());

        mockMvc.perform(post("/api/v1/collector/prices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void should_return_401_when_anonymous_posts_upload() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "proof.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9}
        );

        mockMvc.perform(multipart("/api/v1/uploads/price-photo").file(file))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void should_return_401_when_anonymous_posts_community_price() throws Exception {
        String body = """
                {
                  "productId": 1,
                  "marketId": 1,
                  "price": 10.00,
                  "unit": "kg",
                  "priceDate": "2026-05-01"
                }
                """;

        mockMvc.perform(post("/api/v1/community/prices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void should_return_401_when_anonymous_posts_shortage() throws Exception {
        String body = """
                {
                  "productId": 1,
                  "marketId": 1,
                  "comment": "anonymous shortage"
                }
                """;

        mockMvc.perform(post("/api/v1/stock-shortages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void should_return_401_when_partner_request_without_api_key() throws Exception {
        mockMvc.perform(get("/api/v1/partner/prices/today"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("PARTNER_UNAUTHORIZED"));
    }
}
