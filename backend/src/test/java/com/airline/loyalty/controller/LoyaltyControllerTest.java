package com.airline.loyalty.controller;

import com.airline.loyalty.dto.LoyaltyAccountDto;
import com.airline.loyalty.enums.LoyaltyTier;
import com.airline.loyalty.service.LoyaltyService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = LoyaltyController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class LoyaltyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoyaltyService loyaltyService;

    @Test
    @DisplayName("GET /api/loyalty/account/{accountNumber} - Retrieve loyalty account details")
    void testGetAccountByNumber() throws Exception {
        LoyaltyAccountDto dto = new LoyaltyAccountDto(
                1L, 10L, "SH-88492041", LoyaltyTier.GOLD, "SkyHigh Gold",
                50000, 125000, 52000, 42, new BigDecimal("1.50"),
                true, true, true, 20, true, Instant.now(), Instant.now());

        when(loyaltyService.getAccountByNumber(anyString())).thenReturn(dto);

        mockMvc.perform(get("/api/loyalty/account/SH-88492041"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accountNumber").value("SH-88492041"))
                .andExpect(jsonPath("$.data.tier").value("GOLD"))
                .andExpect(jsonPath("$.data.pointsBalance").value(50000));
    }
}
