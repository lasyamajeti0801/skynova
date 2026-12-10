package com.airline.charter.controller;

import com.airline.charter.dto.CharterAircraftDto;
import com.airline.charter.dto.CharterQuoteDto;
import com.airline.charter.service.CharterFlightService;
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
        controllers = CharterFlightController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class CharterFlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CharterFlightService charterService;

    @Test
    @DisplayName("GET /api/charter/fleet - List available private charter aircraft")
    void testGetAvailableFleet() throws Exception {
        CharterAircraftDto aircraft = new CharterAircraftDto();
        aircraft.setId(1L);
        aircraft.setTailNumber("VT-SNV");
        when(charterService.getAvailableFleet()).thenReturn(List.of(aircraft));

        mockMvc.perform(get("/api/charter/fleet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].tailNumber").value("VT-SNV"));
    }

    @Test
    @DisplayName("GET /api/charter/quotes/CQ-1001 - Retrieve charter quotation")
    void testGetQuote() throws Exception {
        CharterQuoteDto quote = new CharterQuoteDto();
        quote.setId(1L);
        quote.setQuoteNumber("CQ-1001");
        when(charterService.getQuoteByNumber("CQ-1001")).thenReturn(quote);

        mockMvc.perform(get("/api/charter/quotes/CQ-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.quoteNumber").value("CQ-1001"));
    }
}
