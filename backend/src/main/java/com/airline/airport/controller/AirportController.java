package com.airline.airport.controller;

import com.airline.airport.dto.AirportDto;
import com.airline.airport.dto.CreateAirportRequest;
import com.airline.airport.dto.CreateGateRequest;
import com.airline.airport.dto.CreateRunwayRequest;
import com.airline.airport.dto.CreateTerminalRequest;
import com.airline.airport.dto.GateDto;
import com.airline.airport.dto.RunwayDto;
import com.airline.airport.dto.RunwayMaintenanceRequest;
import com.airline.airport.dto.TerminalDto;
import com.airline.airport.enums.GateStatus;
import com.airline.airport.service.AirportService;
import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/airports")
@Tag(name = "Airport & Facilities", description = "Endpoints for managing airports, terminals, gates, and runways")
public class AirportController {

    private final AirportService airportService;

    public AirportController(AirportService airportService) {
        this.airportService = airportService;
    }

    @GetMapping
    @Operation(summary = "Get paginated list of operational airports")
    public ResponseEntity<ApiResponse<PageResponse<AirportDto>>> getAllAirports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        PageResponse<AirportDto> response = airportService.getAllAirports(PageRequest.of(page, size, Sort.by(sortBy)));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search airports by IATA code, city, or name")
    public ResponseEntity<ApiResponse<PageResponse<AirportDto>>> searchAirports(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PageResponse<AirportDto> response = airportService.searchAirports(query, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{iataCode}")
    @Operation(summary = "Get airport specifications by 3-letter IATA code (e.g. JFK)")
    public ResponseEntity<ApiResponse<AirportDto>> getAirportByIata(@PathVariable String iataCode) {
        AirportDto airport = airportService.getAirportByIata(iataCode);
        return ResponseEntity.ok(ApiResponse.ok(airport));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN')")
    @Operation(summary = "Register new airport facility (Super / Airport Admin)")
    public ResponseEntity<ApiResponse<AirportDto>> createAirport(
            @Valid @RequestBody CreateAirportRequest request) {
        AirportDto created = airportService.createAirport(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Airport created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN')")
    @Operation(summary = "Update airport attributes (Super / Airport Admin)")
    public ResponseEntity<ApiResponse<AirportDto>> updateAirport(
            @PathVariable Long id,
            @Valid @RequestBody CreateAirportRequest request) {
        AirportDto updated = airportService.updateAirport(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Airport updated successfully", updated));
    }

    @GetMapping("/{id}/terminals")
    @Operation(summary = "List all terminals for a specified airport")
    public ResponseEntity<ApiResponse<List<TerminalDto>>> getTerminals(@PathVariable Long id) {
        List<TerminalDto> terminals = airportService.getTerminalsByAirport(id);
        return ResponseEntity.ok(ApiResponse.ok(terminals));
    }

    @PostMapping("/{id}/terminals")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN')")
    @Operation(summary = "Add a terminal to an airport")
    public ResponseEntity<ApiResponse<TerminalDto>> createTerminal(
            @PathVariable Long id,
            @Valid @RequestBody CreateTerminalRequest request) {
        request.setAirportId(id);
        TerminalDto created = airportService.createTerminal(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Terminal created successfully", created));
    }

    @GetMapping("/{id}/gates")
    @Operation(summary = "List all gates across terminals for an airport")
    public ResponseEntity<ApiResponse<List<GateDto>>> getGates(@PathVariable Long id) {
        List<GateDto> gates = airportService.getGatesByAirport(id);
        return ResponseEntity.ok(ApiResponse.ok(gates));
    }

    @PostMapping("/terminals/{terminalId}/gates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN')")
    @Operation(summary = "Create a boarding gate in a terminal")
    public ResponseEntity<ApiResponse<GateDto>> createGate(
            @PathVariable Long terminalId,
            @Valid @RequestBody CreateGateRequest request) {
        request.setTerminalId(terminalId);
        GateDto created = airportService.createGate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Gate created successfully", created));
    }

    @PatchMapping("/gates/{gateId}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Update real-time operational status of a gate")
    public ResponseEntity<ApiResponse<GateDto>> updateGateStatus(
            @PathVariable Long gateId,
            @RequestParam GateStatus status) {
        GateDto updated = airportService.updateGateStatus(gateId, status);
        return ResponseEntity.ok(ApiResponse.ok("Gate status updated", updated));
    }

    @GetMapping("/{id}/runways")
    @Operation(summary = "List runways and status for an airport")
    public ResponseEntity<ApiResponse<List<RunwayDto>>> getRunways(@PathVariable Long id) {
        List<RunwayDto> runways = airportService.getRunwaysByAirport(id);
        return ResponseEntity.ok(ApiResponse.ok(runways));
    }

    @PostMapping("/{id}/runways")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN')")
    @Operation(summary = "Register a new runway strip")
    public ResponseEntity<ApiResponse<RunwayDto>> createRunway(
            @PathVariable Long id,
            @Valid @RequestBody CreateRunwayRequest request) {
        request.setAirportId(id);
        RunwayDto created = airportService.createRunway(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Runway created successfully", created));
    }

    @PostMapping("/runways/maintenance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Schedule a runway closure/maintenance window")
    public ResponseEntity<ApiResponse<Void>> scheduleRunwayMaintenance(
            @Valid @RequestBody RunwayMaintenanceRequest request) {
        airportService.scheduleRunwayMaintenance(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Runway maintenance window registered successfully", null));
    }
}
