package com.airline.aircraft.controller;

import com.airline.aircraft.dto.AircraftDto;
import com.airline.aircraft.dto.AircraftModelDto;
import com.airline.aircraft.service.AircraftService;
import com.airline.common.dto.PageResponse;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AircraftController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AircraftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AircraftService aircraftService;

    @Test
    @DisplayName("GET /api/aircraft - Retrieve paginated fleet inventory")
    void testGetAllAircraft() throws Exception {
        AircraftDto dto = new AircraftDto();
        dto.setId(1L);
        dto.setRegistrationNumber("N789SN");
        PageResponse<AircraftDto> page = new PageResponse<>(List.of(dto), 0, 20, 1, 1, true);
        when(aircraftService.getAllAircraft(any())).thenReturn(page);

        mockMvc.perform(get("/api/aircraft"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].registrationNumber").value("N789SN"));
    }

    @Test
    @DisplayName("GET /api/aircraft/models - List certified aircraft models")
    void testGetAllModels() throws Exception {
        AircraftModelDto model = new AircraftModelDto();
        model.setId(1L);
        model.setModelName("Airbus A350-900");
        when(aircraftService.getAllModels()).thenReturn(List.of(model));

        mockMvc.perform(get("/api/aircraft/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].modelName").value("Airbus A350-900"));
    }
}
