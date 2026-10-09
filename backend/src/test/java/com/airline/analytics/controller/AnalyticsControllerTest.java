package com.airline.analytics.controller;

import com.airline.analytics.dto.ExecutiveKpiSummaryDto;
import com.airline.analytics.dto.RouteAnalyticsDto;
import com.airline.analytics.service.AnalyticsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AnalyticsController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyticsService analyticsService;

    @Test
    @DisplayName("GET /api/analytics/kpis - Retrieve executive aviation KPIs")
    void testGetExecutiveKpiSummary() throws Exception {
        ExecutiveKpiSummaryDto summary = new ExecutiveKpiSummaryDto(
                50, 45, 3, 2,
                new BigDecimal("91.50"), new BigDecimal("84.20"),
                new BigDecimal("125000.00"), new BigDecimal("2500.00"),
                new BigDecimal("122500.00"), 4200, 3800, 4,
                new BigDecimal("1.05"), 12, 11,
                new BigDecimal("91.67"), new BigDecimal("68.50"));

        when(analyticsService.getExecutiveKpiSummary()).thenReturn(summary);

        mockMvc.perform(get("/api/analytics/kpis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.onTimePerformancePercentage").value(91.50))
                .andExpect(jsonPath("$.data.totalRevenue").value(125000.00));
    }

    @Test
    @DisplayName("GET /api/analytics/routes - Retrieve route performance analytics")
    void testGetRouteAnalytics() throws Exception {
        RouteAnalyticsDto route = new RouteAnalyticsDto(
                1L, "JFK-LHR", "JFK", "New York", "LHR", "London",
                12, 2800, new BigDecimal("88.40"), new BigDecimal("75000.00"));

        when(analyticsService.getRouteAnalytics()).thenReturn(List.of(route));

        mockMvc.perform(get("/api/analytics/routes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].routeCode").value("JFK-LHR"));
    }
}
