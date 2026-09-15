package com.airline.flight.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
import com.airline.common.utils.SecurityUtils;
import com.airline.flight.dto.CreateFlightRequest;
import com.airline.flight.dto.FlightDelayRequest;
import com.airline.flight.dto.FlightDto;
import com.airline.flight.dto.GateAssignmentRequest;
import com.airline.flight.dto.RunwayAssignmentRequest;
import com.airline.flight.dto.UpdateFlightStatusRequest;
import com.airline.flight.service.FlightOperationsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flight Operations & Dispatch", description = "Endpoints for scheduling flights, dispatch lifecycle, delays, and gate/runway allocation")
public class FlightOperationsController {

    private final FlightOperationsService operationsService;

    public FlightOperationsController(FlightOperationsService operationsService) {
        this.operationsService = operationsService;
    }

    @GetMapping
    @Operation(summary = "Get paginated list of scheduled/operational flights")
    public ResponseEntity<ApiResponse<PageResponse<FlightDto>>> getAllFlights(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledDepartureTime") String sortBy) {
        PageResponse<FlightDto> response = operationsService.getAllFlights(PageRequest.of(page, size, Sort.by(sortBy)));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get flight information by ID")
    public ResponseEntity<ApiResponse<FlightDto>> getFlightById(@PathVariable Long id) {
        FlightDto flight = operationsService.getFlightById(id);
        return ResponseEntity.ok(ApiResponse.ok(flight));
    }

    @GetMapping("/search")
    @Operation(summary = "Search flights by origin, destination, and departure date window")
    public ResponseEntity<ApiResponse<List<FlightDto>>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        List<FlightDto> flights = operationsService.searchFlights(origin, destination, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.ok(flights));
    }

    @GetMapping("/radar/{airportId}")
    @Operation(summary = "Airport flight radar: departures and arrivals within next 24 hours")
    public ResponseEntity<ApiResponse<List<FlightDto>>> getAirportRadar(@PathVariable Long airportId) {
        List<FlightDto> flights = operationsService.getAirportRadarFlights(airportId);
        return ResponseEntity.ok(ApiResponse.ok(flights));
    }

    @PostMapping("/schedule")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Schedule new flight with aircraft, gate, and runway conflict checks")
    public ResponseEntity<ApiResponse<FlightDto>> scheduleFlight(
            @Valid @RequestBody CreateFlightRequest request) {
        FlightDto created = operationsService.scheduleFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Flight scheduled successfully", created));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'GROUND_STAFF')")
    @Operation(summary = "Transition flight lifecycle status (SCHEDULED, BOARDING, DEPARTED, IN_AIR, LANDED, COMPLETED)")
    public ResponseEntity<ApiResponse<FlightDto>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFlightStatusRequest request) {
        String principal = SecurityUtils.getCurrentUserEmail().orElse("OPS_DISPATCHER");
        FlightDto updated = operationsService.updateFlightStatus(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Flight status updated to " + updated.getStatus(), updated));
    }

    @PostMapping("/{id}/delay")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Announce flight delay with IATA reason code")
    public ResponseEntity<ApiResponse<FlightDto>> recordDelay(
            @PathVariable Long id,
            @Valid @RequestBody FlightDelayRequest request) {
        String principal = SecurityUtils.getCurrentUserEmail().orElse("OPS_DISPATCHER");
        FlightDto updated = operationsService.recordFlightDelay(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Flight delay recorded", updated));
    }

    @PostMapping("/assign-gate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Assign or reassign gate with conflict verification")
    public ResponseEntity<ApiResponse<FlightDto>> assignGate(
            @Valid @RequestBody GateAssignmentRequest request) {
        FlightDto updated = operationsService.assignGate(request);
        return ResponseEntity.ok(ApiResponse.ok("Gate assigned successfully", updated));
    }

    @PostMapping("/assign-runway")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRPORT_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Assign takeoff/landing runway with maintenance window check")
    public ResponseEntity<ApiResponse<FlightDto>> assignRunway(
            @Valid @RequestBody RunwayAssignmentRequest request) {
        FlightDto updated = operationsService.assignRunway(request);
        return ResponseEntity.ok(ApiResponse.ok("Runway assigned successfully", updated));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Cancel flight and release airport resource allocations")
    public ResponseEntity<ApiResponse<FlightDto>> cancelFlight(
            @PathVariable Long id,
            @RequestParam String reason) {
        String principal = SecurityUtils.getCurrentUserEmail().orElse("OPS_DISPATCHER");
        FlightDto updated = operationsService.cancelFlight(id, reason, principal);
        return ResponseEntity.ok(ApiResponse.ok("Flight cancelled", updated));
    }
}
