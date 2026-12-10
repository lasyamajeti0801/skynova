package com.airline.engineering.controller;

import com.airline.engineering.dto.AircraftRotablePartDto;
import com.airline.engineering.dto.AircraftTechLogEntryDto;
import com.airline.engineering.service.AircraftEngineeringService;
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
        controllers = AircraftEngineeringController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AircraftEngineeringControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AircraftEngineeringService engineeringService;

    @Test
    @DisplayName("GET /api/engineering/techlog/open-deferrals - List open MEL deferrals")
    void testGetOpenDeferrals() throws Exception {
        AircraftTechLogEntryDto entry = new AircraftTechLogEntryDto();
        entry.setId(1L);
        entry.setLogNumber("TL-2026-001");
        when(engineeringService.getOpenDeferrals()).thenReturn(List.of(entry));

        mockMvc.perform(get("/api/engineering/techlog/open-deferrals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].logNumber").value("TL-2026-001"));
    }

    @Test
    @DisplayName("GET /api/engineering/parts/unserviceable - List unserviceable rotable parts")
    void testGetUnserviceableParts() throws Exception {
        AircraftRotablePartDto part = new AircraftRotablePartDto();
        part.setId(2L);
        part.setSerialNumber("SN-APU-99");
        when(engineeringService.getUnserviceableParts()).thenReturn(List.of(part));

        mockMvc.perform(get("/api/engineering/parts/unserviceable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].serialNumber").value("SN-APU-99"));
    }
}
