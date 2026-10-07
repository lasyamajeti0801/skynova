package com.airline.analytics.service;

import com.airline.analytics.dto.ExecutiveKpiSummaryDto;
import com.airline.analytics.dto.RouteAnalyticsDto;

import java.util.List;

public interface AnalyticsService {

    ExecutiveKpiSummaryDto getExecutiveKpiSummary();

    List<RouteAnalyticsDto> getRouteAnalytics();
}
