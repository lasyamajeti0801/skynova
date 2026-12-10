package com.airline.baggage.controller;

import com.airline.baggage.dto.BaggageItemDto;
import com.airline.baggage.dto.BaggageTrackingDto;
import com.airline.baggage.dto.RegisterBaggageRequest;
import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.enums.CargoCompartment;
import com.airline.baggage.service.BaggageHandlingService;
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
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = BaggageController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class BaggageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BaggageHandlingService baggageService;

    @Test
    @DisplayName("POST /api/baggage/register - Register checked baggage item")
    void testRegisterBaggage() throws Exception {
        RegisterBaggageRequest request = new RegisterBaggageRequest(
                10L, 100L, null, new BigDecimal("22.00"), CargoCompartment.FORWARD_HOLD, "CAROUSEL-1");

        BaggageItemDto response = new BaggageItemDto(
                1L, "0001122334", 10L, "John Doe", "SF1234", 100L, "SF101",
                new BigDecimal("22.00"), BaggageStatus.CHECKED_IN, CargoCompartment.FORWARD_HOLD,
                "E280116012345678", "CAROUSEL-1", Instant.now(), "Check-in Desk");

        when(baggageService.registerBaggage(any())).thenReturn(response);

        mockMvc.perform(post("/api/baggage/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.tagNumber").value("0001122334"))
                .andExpect(jsonPath("$.data.status").value("CHECKED_IN"));
    }

    @Test
    @DisplayName("GET /api/baggage/track/{tagNumber} - Track baggage by tag number")
    void testTrackBaggage() throws Exception {
        BaggageItemDto bag = new BaggageItemDto(
                1L, "0001122334", 10L, "John Doe", "SF1234", 100L, "SF101",
                new BigDecimal("22.00"), BaggageStatus.LOADED, CargoCompartment.FORWARD_HOLD,
                "E280116012345678", "CAROUSEL-1", Instant.now(), "Ramp Loader");

        BaggageTrackingDto tracking = new BaggageTrackingDto(bag, 3, Collections.emptyList());

        when(baggageService.trackBaggageByTag("0001122334")).thenReturn(tracking);

        mockMvc.perform(get("/api/baggage/track/0001122334"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.currentStageIndex").value(3))
                .andExpect(jsonPath("$.data.baggage.status").value("LOADED"));
    }
}
