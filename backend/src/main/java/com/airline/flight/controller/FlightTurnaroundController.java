package com.airline.flight.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.flight.dto.FlightTurnaroundDto;
import com.airline.flight.dto.UpdateTurnaroundRequest;
import com.airline.flight.service.FlightTurnaroundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/turnaround")
@Tag(name = "Flight Turnaround Logistics", description = "Endpoints for ramp turnaround milestone tracking (cleaning, refueling, catering, baggage)")
public class FlightTurnaroundController {

    private final FlightTurnaroundService turnaroundService;

    public FlightTurnaroundController(FlightTurnaroundService turnaroundService) {
        this.turnaroundService = turnaroundService;
    }

    @GetMapping("/{flightId}")
    @Operation(summary = "Get ground turnaround milestone status for a flight")
    public ResponseEntity<ApiResponse<FlightTurnaroundDto>> getTurnaround(@PathVariable Long flightId) {
        FlightTurnaroundDto turnaround = turnaroundService.getTurnaroundByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(turnaround));
    }

    @PatchMapping("/{flightId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'GROUND_STAFF')")
    @Operation(summary = "Update turnaround milestones (Ramp / Ground Staff)")
    public ResponseEntity<ApiResponse<FlightTurnaroundDto>> updateTurnaround(
            @PathVariable Long flightId,
            @RequestBody UpdateTurnaroundRequest request) {
        FlightTurnaroundDto updated = turnaroundService.updateMilestones(flightId, request);
        return ResponseEntity.ok(ApiResponse.ok("Turnaround milestones updated", updated));
    }
}
