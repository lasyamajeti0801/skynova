package com.airline.guidance.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.guidance.dto.AerodromeSurfaceNodeDto;
import com.airline.guidance.dto.AerodromeTaxiClearanceDto;
import com.airline.guidance.dto.IssueTaxiClearanceRequest;
import com.airline.guidance.enums.TaxiClearanceStatus;
import com.airline.guidance.service.AerodromeGuidanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/guidance")
@Tag(name = "Aerodrome Surface Guidance (A-SMGCS)", description = "Endpoints for airport taxiway network nodes, CAT III stop bars, and automated taxi routing clearances")
public class AerodromeGuidanceController {

    private final AerodromeGuidanceService guidanceService;

    public AerodromeGuidanceController(AerodromeGuidanceService guidanceService) {
        this.guidanceService = guidanceService;
    }

    @GetMapping("/nodes/{airportId}")
    @Operation(summary = "Retrieve aerodrome surface movement nodes, holding points, and taxi intersections")
    public ResponseEntity<ApiResponse<List<AerodromeSurfaceNodeDto>>> getSurfaceNodes(
            @PathVariable Long airportId) {
        List<AerodromeSurfaceNodeDto> nodes = guidanceService.getSurfaceNodesByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(nodes));
    }

    @PutMapping("/nodes/{nodeId}/stopbar")
    @Operation(summary = "Toggle CAT III runway entry stop bar illumination (Red / De-illuminated)")
    public ResponseEntity<ApiResponse<AerodromeSurfaceNodeDto>> toggleStopBar(
            @PathVariable Long nodeId,
            @RequestParam boolean illuminate) {
        AerodromeSurfaceNodeDto node = guidanceService.toggleStopBar(nodeId, illuminate);
        return ResponseEntity.ok(ApiResponse.ok("Stop bar state updated", node));
    }

    @PostMapping("/clearance")
    @Operation(summary = "Issue progressive taxi clearance, routing path, and transponder assignment")
    public ResponseEntity<ApiResponse<AerodromeTaxiClearanceDto>> issueTaxiClearance(
            @Valid @RequestBody IssueTaxiClearanceRequest request) {
        AerodromeTaxiClearanceDto clearance = guidanceService.issueTaxiClearance(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Taxi clearance issued", clearance));
    }

    @PutMapping("/clearance/status")
    @Operation(summary = "Update taxi clearance status (ISSUED, ACTIVE, HOLD_SHORT, COMPLETED)")
    public ResponseEntity<ApiResponse<AerodromeTaxiClearanceDto>> updateClearanceStatus(
            @RequestParam String clearanceCode,
            @RequestParam TaxiClearanceStatus status) {
        AerodromeTaxiClearanceDto clearance = guidanceService.updateClearanceStatus(clearanceCode, status);
        return ResponseEntity.ok(ApiResponse.ok("Clearance status updated", clearance));
    }

    @GetMapping("/clearance/flight/{flightId}")
    @Operation(summary = "Get active and past surface movement taxi clearances for a flight")
    public ResponseEntity<ApiResponse<List<AerodromeTaxiClearanceDto>>> getClearancesByFlight(
            @PathVariable Long flightId) {
        List<AerodromeTaxiClearanceDto> clearances = guidanceService.getClearancesByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(clearances));
    }
}
