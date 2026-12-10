package com.airline.atc.controller;

import com.airline.atc.dto.GroundMovementRadarDto;
import com.airline.atc.service.AtcGroundService;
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

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AtcGroundController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AtcGroundControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AtcGroundService atcGroundService;

    @Test
    @DisplayName("GET /api/atc/radar/{airportId} - Retrieve airport ground radar")
    void testGetGroundRadar() throws Exception {
        GroundMovementRadarDto dto = new GroundMovementRadarDto(
                1L, "JFK", "John F. Kennedy", List.of(), List.of(), 5, 2, 2, 1);

        when(atcGroundService.getGroundRadar(anyLong())).thenReturn(dto);

        mockMvc.perform(get("/api/atc/radar/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.airportIata").value("JFK"))
                .andExpect(jsonPath("$.data.aircraftOnGroundCount").value(5));
    }
}
