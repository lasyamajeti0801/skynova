package com.airline.flight.service;

import com.airline.common.dto.PageResponse;
import com.airline.flight.dto.CreateRouteRequest;
import com.airline.flight.dto.RouteDto;
import com.airline.flight.enums.RouteStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RouteService {

    PageResponse<RouteDto> getAllRoutes(Pageable pageable);

    PageResponse<RouteDto> searchRoutes(String query, Pageable pageable);

    RouteDto getRouteById(Long id);

    List<RouteDto> getRoutesByAirline(Long airlineId);

    RouteDto createRoute(CreateRouteRequest request);

    void updateRouteStatus(Long id, RouteStatus status);
}
