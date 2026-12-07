package com.airline.brs.controller;

import com.airline.brs.dto.BaggageTrackingScanEventDto;
import com.airline.brs.dto.SecurityScreeningLaneDto;
import com.airline.brs.service.BaggageReconciliationService;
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
        controllers = BaggageReconciliationController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class BaggageReconciliationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BaggageReconciliationService brsService;

    @Test
    @DisplayName("GET /api/brs/history/1 - Retrieve IATA Res 753 scan history")
    void testGetHistory() throws Exception {
        BaggageTrackingScanEventDto event = new BaggageTrackingScanEventDto();
        event.setId(1L);
        event.setTagNumber("SN7530001");
        when(brsService.getScanHistoryByBaggage(1L)).thenReturn(List.of(event));

        mockMvc.perform(get("/api/brs/history/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].tagNumber").value("SN7530001"));
    }

    @Test
    @DisplayName("GET /api/brs/lanes/1 - Retrieve airport security screening lanes")
    void testGetScreeningLanes() throws Exception {
        SecurityScreeningLaneDto lane = new SecurityScreeningLaneDto(1L, 1L, "DEL", "EDS-01", "Rapiscan 920CT", 1200, true);
        when(brsService.getScreeningLanesByAirport(1L)).thenReturn(List.of(lane));

        mockMvc.perform(get("/api/brs/lanes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].laneIdentifier").value("EDS-01"));
    }
}
