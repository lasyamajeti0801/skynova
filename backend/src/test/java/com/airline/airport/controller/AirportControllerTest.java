package com.airline.airport.controller;

import com.airline.airport.dto.AirportDto;
import com.airline.airport.dto.CreateAirportRequest;
import com.airline.airport.service.AirportService;
import com.airline.common.dto.PageResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AirportController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AirportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AirportService airportService;

    @Test
    @DisplayName("GET /api/airports - Retrieve paginated airports")
    void testGetAllAirports() throws Exception {
        AirportDto airport = new AirportDto(
                1L, "Heathrow Airport", "LHR", "EGLL", "London", "UK",
                "Europe/London", BigDecimal.ZERO, BigDecimal.ZERO, "ACTIVE", 2, 2, Instant.now()
        );
        PageResponse<AirportDto> page = new PageResponse<>(List.of(airport), 0, 20, 1, 1, true);

        when(airportService.getAllAirports(any())).thenReturn(page);

        mockMvc.perform(get("/api/airports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].iataCode").value("LHR"));
    }

    @Test
    @DisplayName("GET /api/airports/JFK - Retrieve airport by IATA")
    void testGetAirportByIata() throws Exception {
        AirportDto airport = new AirportDto(
                1L, "JFK Airport", "JFK", "KJFK", "New York", "USA",
                "America/New_York", BigDecimal.ZERO, BigDecimal.ZERO, "ACTIVE", 4, 4, Instant.now()
        );

        when(airportService.getAirportByIata("JFK")).thenReturn(airport);

        mockMvc.perform(get("/api/airports/JFK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.iataCode").value("JFK"));
    }

    @Test
    @DisplayName("POST /api/airports - Validation failure on invalid IATA code length")
    void testCreateAirport_ValidationFailure() throws Exception {
        CreateAirportRequest request = new CreateAirportRequest(
                "Invalid Airport", "TOOLONG", "KJFK", "City", "Country", "UTC", null, null
        );

        mockMvc.perform(post("/api/airports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
    }
}
