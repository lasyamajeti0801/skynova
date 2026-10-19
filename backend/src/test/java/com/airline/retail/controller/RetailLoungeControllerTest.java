package com.airline.retail.controller;

import com.airline.retail.dto.DutyFreeProductDto;
import com.airline.retail.enums.ProductCategory;
import com.airline.retail.service.RetailLoungeService;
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
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = RetailLoungeController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class RetailLoungeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RetailLoungeService retailService;

    @Test
    @DisplayName("GET /api/retail/duty-free/catalog - Retrieve duty free catalog")
    void testGetDutyFreeCatalog() throws Exception {
        DutyFreeProductDto product = new DutyFreeProductDto(
                1L, 10L, "World Duty Free", "SKU100", "Chanel No. 5", "Chanel",
                ProductCategory.PERFUMES_COSMETICS, "Perfumes",
                new BigDecimal("150.00"), new BigDecimal("120.00"),
                new BigDecimal("20.0"), "USD", 20, true, true);

        when(retailService.getDutyFreeCatalog()).thenReturn(List.of(product));

        mockMvc.perform(get("/api/retail/duty-free/catalog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].productName").value("Chanel No. 5"))
                .andExpect(jsonPath("$.data[0].dutyFreePrice").value(120.00));
    }
}
