package com.airline.sustainability.controller;

import com.airline.sustainability.dto.CarbonOffsetProjectDto;
import com.airline.sustainability.dto.SafFuelDepotDto;
import com.airline.sustainability.service.SustainabilitySafService;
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
        controllers = SustainabilitySafController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class SustainabilitySafControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SustainabilitySafService sustainabilityService;

    @Test
    @DisplayName("GET /api/sustainability/saf/depots/1 - List SAF fuel depots")
    void testGetSafDepots() throws Exception {
        SafFuelDepotDto depot = new SafFuelDepotDto();
        depot.setId(1L);
        depot.setDepotName("DEL SAF Hydrant");
        when(sustainabilityService.getDepotsByAirport(1L)).thenReturn(List.of(depot));

        mockMvc.perform(get("/api/sustainability/saf/depots/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].depotName").value("DEL SAF Hydrant"));
    }

    @Test
    @DisplayName("GET /api/sustainability/offsets/projects - List active carbon offset projects")
    void testGetOffsetProjects() throws Exception {
        CarbonOffsetProjectDto project = new CarbonOffsetProjectDto();
        project.setId(1L);
        project.setProjectName("Himalayan Reforestation");
        when(sustainabilityService.getActiveOffsetProjects()).thenReturn(List.of(project));

        mockMvc.perform(get("/api/sustainability/offsets/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].projectName").value("Himalayan Reforestation"));
    }
}
