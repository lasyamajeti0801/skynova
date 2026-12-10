package com.airline.flight.controller;

import com.airline.common.dto.PageResponse;
import com.airline.flight.dto.RouteDto;
import com.airline.flight.service.RouteService;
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
        controllers = RouteController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class RouteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RouteService routeService;

    @Test
    @DisplayName("GET /api/routes - Retrieve paginated flight routes")
    void testGetAllRoutes() throws Exception {
        RouteDto route = new RouteDto();
        route.setId(1L);
        route.setOriginIata("DEL");
        route.setDestinationIata("LHR");
        when(routeService.getAllRoutes(any()))
                .thenReturn(new PageResponse<>(List.of(route), 0, 20, 1, 1, true));

        mockMvc.perform(get("/api/routes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].originIata").value("DEL"));
    }

    @Test
    @DisplayName("GET /api/routes/airline/1 - Retrieve routes by airline")
    void testGetRoutesByAirline() throws Exception {
        when(routeService.getRoutesByAirline(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/routes/airline/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
