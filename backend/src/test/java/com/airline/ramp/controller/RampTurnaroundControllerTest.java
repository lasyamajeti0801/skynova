package com.airline.ramp.controller;

import com.airline.ramp.dto.AircraftTurnaroundScheduleDto;
import com.airline.ramp.dto.GroundSupportEquipmentDto;
import com.airline.ramp.service.RampTurnaroundService;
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
        controllers = RampTurnaroundController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class RampTurnaroundControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RampTurnaroundService rampService;

    @Test
    @DisplayName("GET /api/ramp/turnaround/1 - Retrieve turnaround schedule")
    void testGetTurnaround() throws Exception {
        AircraftTurnaroundScheduleDto dto = new AircraftTurnaroundScheduleDto();
        dto.setId(1L);
        dto.setFlightNumber("SN-402");
        when(rampService.getOrCreateTurnaround(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/ramp/turnaround/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.flightNumber").value("SN-402"));
    }

    @Test
    @DisplayName("GET /api/ramp/gse/1 - List ground support equipment at airport")
    void testGetGse() throws Exception {
        GroundSupportEquipmentDto gse = new GroundSupportEquipmentDto();
        gse.setId(1L);
        gse.setGseCode("GPU-04");
        when(rampService.getGseByAirport(1L)).thenReturn(List.of(gse));

        mockMvc.perform(get("/api/ramp/gse/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].gseCode").value("GPU-04"));
    }
}
