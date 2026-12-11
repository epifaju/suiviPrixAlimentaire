// ============================================================
// Fichier : backend/src/test/java/com/foodprice/controller/UploadProductImageControllerTest.java
// Étape   : Produit + image – tests upload catalogue
// Rôle    : ADMIN 200 / USER 403 / MIME invalide → UPLOAD_INVALID_TYPE
// ============================================================
package com.foodprice.controller;

import com.foodprice.common.PriceExceptionHandler;
import com.foodprice.config.PartnerApiProperties;
import com.foodprice.config.SecurityConfig;
import com.foodprice.config.UploadProperties;
import com.foodprice.security.JwtAuthenticationFilter;
import com.foodprice.security.PartnerApiKeyFilter;
import com.foodprice.service.FileStorageService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UploadController.class)
@Import({
        SecurityConfig.class,
        PartnerApiKeyFilter.class,
        PriceExceptionHandler.class,
        FileStorageService.class,
        UploadProductImageControllerTest.UploadTestConfig.class
})
@EnableConfigurationProperties(PartnerApiProperties.class)
class UploadProductImageControllerTest {

    @TestConfiguration
    static class UploadTestConfig {
        @Bean
        UploadProperties uploadProperties() throws IOException {
            return new UploadProperties(
                    Files.createTempDirectory("fpt-product-upload-test").toString(),
                    5_242_880L
            );
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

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
    @WithMockUser(roles = "ADMIN")
    void should_return_200_when_admin_uploads_product_image() throws Exception {
        byte[] jpeg = new byte[]{
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00
        };
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "product.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                jpeg
        );

        mockMvc.perform(multipart("/api/v1/uploads/product-image").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.url").value(startsWith("/uploads/products/")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void should_return_403_when_user_uploads_product_image() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "product.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9}
        );

        mockMvc.perform(multipart("/api/v1/uploads/product-image").file(file))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void should_reject_invalid_mime_when_admin_uploads_product_image() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notes.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "not-an-image".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/uploads/product-image").file(file))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("UPLOAD_INVALID_TYPE"));
    }
}
