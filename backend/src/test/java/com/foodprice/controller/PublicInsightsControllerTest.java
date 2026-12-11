package com.foodprice.controller;

import com.foodprice.dto.phase2.PublicInsightsResponse;
import com.foodprice.service.PublicInsightsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PublicInsightsController.class)
@AutoConfigureMockMvc(addFilters = false)
class PublicInsightsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PublicInsightsService publicInsightsService;

    @Test
    void getPublicInsights_returnsOk() throws Exception {
        when(publicInsightsService.getPublicInsights())
                .thenReturn(new PublicInsightsResponse(0, BigDecimal.ZERO, List.of(), List.of(), "test"));

        mockMvc.perform(get("/api/v1/insights/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
