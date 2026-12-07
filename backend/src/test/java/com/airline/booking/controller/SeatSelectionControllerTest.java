package com.airline.booking.controller;

import com.airline.booking.service.SeatSelectionService;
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

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = SeatSelectionController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class SeatSelectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeatSelectionService seatSelectionService;

    @Test
    @DisplayName("GET /api/seats/flight/1 - Retrieve cabin seat map")
    void testGetSeatMap() throws Exception {
        when(seatSelectionService.getSeatMapForFlight(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/seats/flight/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("DELETE /api/seats/flight/1/seat/12/lock - Release seat lock")
    void testReleaseLock() throws Exception {
        doNothing().when(seatSelectionService).releaseSeatLock(1L, 12L);

        mockMvc.perform(delete("/api/seats/flight/1/seat/12/lock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
