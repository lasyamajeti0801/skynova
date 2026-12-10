package com.airline.flight.controller;

import com.airline.common.dto.PageResponse;
import com.airline.flight.dto.CreateFlightRequest;
import com.airline.flight.dto.FlightDto;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.service.FlightOperationsService;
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
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = FlightOperationsController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class FlightOperationsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FlightOperationsService operationsService;

    @Test
    @DisplayName("GET /api/flights - Query operational flights")
    void testGetAllFlights() throws Exception {
        FlightDto flight = new FlightDto();
        flight.setId(10L);
        flight.setFlightNumber("SF101");
        flight.setStatus(FlightStatus.SCHEDULED);
        flight.setOriginIata("JFK");
        flight.setDestinationIata("LHR");

        PageResponse<FlightDto> page = new PageResponse<>(List.of(flight), 0, 20, 1, 1, true);

        when(operationsService.getAllFlights(any())).thenReturn(page);

        mockMvc.perform(get("/api/flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].flightNumber").value("SF101"));
    }

    @Test
    @DisplayName("POST /api/flights/schedule - Validation rejection on malformed flight number")
    void testScheduleFlight_ValidationFailure() throws Exception {
        Instant dep = Instant.now().plus(2, ChronoUnit.DAYS);
        Instant arr = dep.plus(5, ChronoUnit.HOURS);

        CreateFlightRequest request = new CreateFlightRequest(
                "INVALID_NUMBER_TOO_LONG", 1L, 2L, 3L, dep, arr, new BigDecimal("450.00")
        );

        mockMvc.perform(post("/api/flights/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
    }
}
