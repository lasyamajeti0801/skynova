package com.airline.flight.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
import com.airline.flight.dto.CreateRouteRequest;
import com.airline.flight.dto.RouteDto;
import com.airline.flight.enums.RouteStatus;
import com.airline.flight.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
@Tag(name = "Flight Routes", description = "Endpoints for defining origin-destination routes, distances, and duration")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping
    @Operation(summary = "Get paginated list of active flight routes")
    public ResponseEntity<ApiResponse<PageResponse<RouteDto>>> getAllRoutes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "distanceKm") String sortBy) {
        PageResponse<RouteDto> response = routeService.getAllRoutes(PageRequest.of(page, size, Sort.by(sortBy)));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search routes by airport code (e.g. JFK) or airline name")
    public ResponseEntity<ApiResponse<PageResponse<RouteDto>>> searchRoutes(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PageResponse<RouteDto> response = routeService.searchRoutes(query, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get route details by ID")
    public ResponseEntity<ApiResponse<RouteDto>> getRouteById(@PathVariable Long id) {
        RouteDto route = routeService.getRouteById(id);
        return ResponseEntity.ok(ApiResponse.ok(route));
    }

    @GetMapping("/airline/{airlineId}")
    @Operation(summary = "List all routes operated by an airline")
    public ResponseEntity<ApiResponse<List<RouteDto>>> getRoutesByAirline(@PathVariable Long airlineId) {
        List<RouteDto> routes = routeService.getRoutesByAirline(airlineId);
        return ResponseEntity.ok(ApiResponse.ok(routes));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Define and register a new flight route")
    public ResponseEntity<ApiResponse<RouteDto>> createRoute(
            @Valid @RequestBody CreateRouteRequest request) {
        RouteDto created = routeService.createRoute(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Route created successfully", created));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Update route operating status (ACTIVE, SUSPENDED)")
    public ResponseEntity<ApiResponse<Void>> updateRouteStatus(
            @PathVariable Long id,
            @RequestParam RouteStatus status) {
        routeService.updateRouteStatus(id, status);
        return ResponseEntity.ok(ApiResponse.ok("Route status updated", null));
    }
}
