package com.airline.navigation.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.navigation.dto.CreateNavigationProcedureRequest;
import com.airline.navigation.dto.NavigationProcedureDto;
import com.airline.navigation.enums.NavigationProcedureType;
import com.airline.navigation.service.NavigationProcedureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/navigation")
@Tag(name = "Instrument Navigation Procedures (SID / STAR)", description = "Endpoints for terminal airspace Standard Instrument Departures (SIDs), Standard Terminal Arrivals (STARs), and waypoint altitude/speed constraints")
public class NavigationProcedureController {

    private final NavigationProcedureService procedureService;

    public NavigationProcedureController(NavigationProcedureService procedureService) {
        this.procedureService = procedureService;
    }

    @GetMapping("/procedures/{airportId}")
    @Operation(summary = "Get all terminal navigation procedures for an aerodrome")
    public ResponseEntity<ApiResponse<List<NavigationProcedureDto>>> getProcedures(
            @PathVariable Long airportId) {
        List<NavigationProcedureDto> procedures = procedureService.getProceduresByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(procedures));
    }

    @GetMapping("/procedures/{airportId}/type")
    @Operation(summary = "Filter aerodrome procedures by type (SID, STAR, RNAV_TRANSITION)")
    public ResponseEntity<ApiResponse<List<NavigationProcedureDto>>> getProceduresByType(
            @PathVariable Long airportId,
            @RequestParam NavigationProcedureType type) {
        List<NavigationProcedureDto> procedures = procedureService.getProceduresByAirportAndType(airportId, type);
        return ResponseEntity.ok(ApiResponse.ok(procedures));
    }

    @GetMapping("/procedure/{procedureId}")
    @Operation(summary = "Get full waypoint sequence and profile constraints for a procedure")
    public ResponseEntity<ApiResponse<NavigationProcedureDto>> getProcedure(
            @PathVariable Long procedureId) {
        NavigationProcedureDto procedure = procedureService.getProcedureById(procedureId);
        return ResponseEntity.ok(ApiResponse.ok(procedure));
    }

    @PostMapping("/procedure")
    @Operation(summary = "Publish and chart a new instrument navigation procedure")
    public ResponseEntity<ApiResponse<NavigationProcedureDto>> createProcedure(
            @Valid @RequestBody CreateNavigationProcedureRequest request) {
        NavigationProcedureDto procedure = procedureService.createProcedure(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Navigation procedure published", procedure));
    }
}
