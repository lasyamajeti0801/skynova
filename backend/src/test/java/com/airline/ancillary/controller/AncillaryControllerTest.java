package com.airline.ancillary.controller;

import com.airline.ancillary.dto.AncillaryItemDto;
import com.airline.ancillary.enums.AncillaryCategory;
import com.airline.ancillary.service.AncillaryService;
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
        controllers = AncillaryController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AncillaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AncillaryService ancillaryService;

    @Test
    @DisplayName("GET /api/ancillary/catalog - Retrieve active ancillary catalog")
    void testGetCatalog() throws Exception {
        AncillaryItemDto item = new AncillaryItemDto(
                1L, "WIFI-FLT-SURF", AncillaryCategory.SATELLITE_WIFI,
                "In-Flight Connectivity", "Full Flight Wi-Fi",
                "High speed internet", new BigDecimal("18.50"), "USD", "ALL", true);

        when(ancillaryService.getCatalog()).thenReturn(List.of(item));

        mockMvc.perform(get("/api/ancillary/catalog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].serviceCode").value("WIFI-FLT-SURF"))
                .andExpect(jsonPath("$.data[0].price").value(18.50));
    }
}
