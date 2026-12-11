// ============================================================
// Fichier : backend/src/test/java/com/foodprice/controller/SignupControllerTest.java
// Étape   : P1 – Self-register USER
// Rôle    : Tests MockMvc signup (201 USER, 409 doublon, 429 rate-limit)
// ============================================================
package com.foodprice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodprice.common.PriceExceptionHandler;
import com.foodprice.config.RateLimitConfig;
import com.foodprice.config.SecurityConfig;
import com.foodprice.dto.auth.SignupRequest;
import com.foodprice.dto.auth.UserSummaryDto;
import com.foodprice.entity.enums.UserRole;
import com.foodprice.exception.DuplicateEntryException;
import com.foodprice.security.JwtAuthenticationFilter;
import com.foodprice.security.PartnerApiKeyFilter;
import com.foodprice.service.SignupService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SignupController.class)
@Import({SecurityConfig.class, RateLimitConfig.class, PriceExceptionHandler.class})
class SignupControllerTest {

    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SignupService signupService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private PartnerApiKeyFilter partnerApiKeyFilter;

    @BeforeEach
    void securityFiltersPassThrough() throws Exception {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());

        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(partnerApiKeyFilter).doFilter(any(), any(), any());
    }

    @Test
    void should_create_USER_account_when_signup_is_valid() throws Exception {
        String email = "signup-" + UUID.randomUUID() + "@foodprice.local";
        SignupRequest request = new SignupRequest(email, PASSWORD, "Signup User", null);
        when(signupService.signup(any(SignupRequest.class), anyString()))
                .thenReturn(new UserSummaryDto(42L, email, "Signup User", UserRole.USER, null, true));

        mockMvc.perform(post("/api/v1/auth/signup")
                        .header("X-Forwarded-For", "198.51.100.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value(email))
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    void should_return_409_when_email_already_exists() throws Exception {
        SignupRequest request = new SignupRequest(
                "dup@foodprice.local",
                PASSWORD,
                "Dup User",
                null
        );
        when(signupService.signup(any(SignupRequest.class), anyString()))
                .thenThrow(new DuplicateEntryException("Email already registered", "EMAIL_ALREADY_EXISTS"));

        mockMvc.perform(post("/api/v1/auth/signup")
                        .header("X-Forwarded-For", "198.51.100.11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
    }

    @Test
    void should_return_429_when_signup_rate_limit_exceeded() throws Exception {
        String clientIp = "198.51.100." + (80 + (int) (Math.random() * 50));
        when(signupService.signup(any(SignupRequest.class), anyString()))
                .thenReturn(new UserSummaryDto(1L, "ok@foodprice.local", "OK", UserRole.USER, null, true));

        int lastStatus = 201;
        for (int i = 0; i < 12; i++) {
            SignupRequest request = new SignupRequest(
                    "rl-" + UUID.randomUUID() + "@foodprice.local",
                    PASSWORD,
                    "Rate Limit User " + i,
                    null
            );
            lastStatus = mockMvc.perform(post("/api/v1/auth/signup")
                            .header("X-Forwarded-For", clientIp)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andReturn()
                    .getResponse()
                    .getStatus();
            if (lastStatus == 429) {
                break;
            }
        }

        org.assertj.core.api.Assertions.assertThat(lastStatus).isEqualTo(429);

        SignupRequest overflow = new SignupRequest(
                "rl-overflow-" + UUID.randomUUID() + "@foodprice.local",
                PASSWORD,
                "Overflow",
                null
        );
        mockMvc.perform(post("/api/v1/auth/signup")
                        .header("X-Forwarded-For", clientIp)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overflow)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEEDED"));
    }
}
