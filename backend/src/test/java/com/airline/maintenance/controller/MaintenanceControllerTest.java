package com.airline.maintenance.controller;

import com.airline.maintenance.dto.AirworthinessCheckResultDto;
import com.airline.maintenance.dto.MaintenanceLogDto;
import com.airline.maintenance.service.AircraftMaintenanceService;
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
        controllers = MaintenanceController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class MaintenanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AircraftMaintenanceService maintenanceService;

    @Test
    @DisplayName("GET /api/maintenance/aircraft/1 - Retrieve aircraft MRO logs")
    void testGetLogsByAircraft() throws Exception {
        MaintenanceLogDto log = new MaintenanceLogDto();
        log.setId(1L);
        log.setLogNumber("MRO-2026-10");
        when(maintenanceService.getLogsByAircraft(1L)).thenReturn(List.of(log));

        mockMvc.perform(get("/api/maintenance/aircraft/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].logNumber").value("MRO-2026-10"));
    }

    @Test
    @DisplayName("GET /api/maintenance/airworthiness/1 - Check aircraft airworthiness")
    void testCheckAirworthiness() throws Exception {
        AirworthinessCheckResultDto result = new AirworthinessCheckResultDto();
        when(maintenanceService.checkAircraftAirworthiness(1L)).thenReturn(result);

        mockMvc.perform(get("/api/maintenance/airworthiness/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
