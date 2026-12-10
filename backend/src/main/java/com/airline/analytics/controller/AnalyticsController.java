package com.airline.analytics.controller;

import com.airline.analytics.dto.ExecutiveKpiSummaryDto;
import com.airline.analytics.dto.RouteAnalyticsDto;
import com.airline.analytics.service.AnalyticsService;
import com.airline.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Executive Operational Analytics & KPIs", description = "Endpoints for airline operational metrics, On-Time Performance (OTP), Load Factors, and Route Profitability")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/kpis")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_DIRECTOR', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Get high-level executive aviation operational KPIs (OTP, Load Factor, Revenue, Fleet Availability, NPS)")
    public ResponseEntity<ApiResponse<ExecutiveKpiSummaryDto>> getExecutiveKpiSummary() {
        ExecutiveKpiSummaryDto kpis = analyticsService.getExecutiveKpiSummary();
        return ResponseEntity.ok(ApiResponse.ok(kpis));
    }

    @GetMapping("/routes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_DIRECTOR', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Get route-level operational performance, passenger volumes, and revenue analytics")
    public ResponseEntity<ApiResponse<List<RouteAnalyticsDto>>> getRouteAnalytics() {
        List<RouteAnalyticsDto> routes = analyticsService.getRouteAnalytics();
        return ResponseEntity.ok(ApiResponse.ok(routes));
    }
}
