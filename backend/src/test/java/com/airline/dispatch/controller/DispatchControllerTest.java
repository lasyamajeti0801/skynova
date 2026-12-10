package com.airline.dispatch.controller;

import com.airline.dispatch.dto.AviationWeatherReportDto;
import com.airline.dispatch.enums.FlightCategory;
import com.airline.dispatch.service.DispatchService;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = DispatchController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class DispatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DispatchService dispatchService;

    @Test
    @DisplayName("GET /api/dispatch/weather/{airportIata} - Retrieve METAR weather")
    void testGetLatestWeather() throws Exception {
        AviationWeatherReportDto wx = new AviationWeatherReportDto(
                1L, "JFK", "METAR", "KJFK 24012KT 10SM 22/14",
                FlightCategory.VFR, "Visual Flight Rules", 240, 12, null,
                new BigDecimal("10.0"), new BigDecimal("1013.2"), 22, 14, Instant.now());

        when(dispatchService.getLatestWeather("JFK")).thenReturn(wx);

        mockMvc.perform(get("/api/dispatch/weather/JFK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.airportIata").value("JFK"))
                .andExpect(jsonPath("$.data.flightCategory").value("VFR"));
    }
}
