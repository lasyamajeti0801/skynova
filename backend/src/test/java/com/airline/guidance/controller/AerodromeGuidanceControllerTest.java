package com.airline.guidance.controller;

import com.airline.guidance.dto.AerodromeSurfaceNodeDto;
import com.airline.guidance.dto.AerodromeTaxiClearanceDto;
import com.airline.guidance.service.AerodromeGuidanceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AerodromeGuidanceController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AerodromeGuidanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AerodromeGuidanceService guidanceService;

    @Test
    @DisplayName("GET /api/guidance/nodes/1 - Retrieve airport surface guidance nodes")
    void testGetSurfaceNodes() throws Exception {
        AerodromeSurfaceNodeDto node = new AerodromeSurfaceNodeDto();
        node.setId(1L);
        node.setNodeIdentifier("TWY-A3");
        when(guidanceService.getSurfaceNodesByAirport(1L)).thenReturn(List.of(node));

        mockMvc.perform(get("/api/guidance/nodes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].nodeIdentifier").value("TWY-A3"));
    }

    @Test
    @DisplayName("GET /api/guidance/clearance/flight/5 - Retrieve taxi clearances by flight")
    void testGetClearancesByFlight() throws Exception {
        AerodromeTaxiClearanceDto clearance = new AerodromeTaxiClearanceDto();
        clearance.setId(10L);
        clearance.setClearanceCode("CLR-001");
        when(guidanceService.getClearancesByFlight(5L)).thenReturn(List.of(clearance));

        mockMvc.perform(get("/api/guidance/clearance/flight/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].clearanceCode").value("CLR-001"));
    }
}
