package com.airline.airline.controller;

import com.airline.airline.dto.AirlineDto;
import com.airline.airline.service.AirlineService;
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
        controllers = AirlineController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AirlineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AirlineService airlineService;

    @Test
    @DisplayName("GET /api/airlines - Retrieve paginated airlines")
    void testGetAllAirlines() throws Exception {
        AirlineDto dto = new AirlineDto();
        dto.setId(1L);
        dto.setIataCode("SN");
        dto.setName("SkyNova Airways");
        when(airlineService.getAllAirlines(any()))
                .thenReturn(new PageResponse<>(List.of(dto), 0, 20, 1, 1, true));

        mockMvc.perform(get("/api/airlines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].iataCode").value("SN"));
    }

    @Test
    @DisplayName("GET /api/airlines/SN - Retrieve airline by IATA code")
    void testGetAirlineByIata() throws Exception {
        AirlineDto dto = new AirlineDto();
        dto.setId(1L);
        dto.setIataCode("SN");
        when(airlineService.getAirlineByIata("SN")).thenReturn(dto);

        mockMvc.perform(get("/api/airlines/SN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.iataCode").value("SN"));
    }
}
