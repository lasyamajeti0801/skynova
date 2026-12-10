package com.airline.engineering.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.engineering.dto.AircraftRotablePartDto;
import com.airline.engineering.dto.AircraftTechLogEntryDto;
import com.airline.engineering.dto.CreateTechLogEntryRequest;
import com.airline.engineering.service.AircraftEngineeringService;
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
@RequestMapping("/api/engineering")
@Tag(name = "Airline Engineering Technical Logbook (TechLog) & Rotables", description = "Endpoints for aircraft defect logging, Minimum Equipment List (MEL) deferrals, and line maintenance parts tracking")
public class AircraftEngineeringController {

    private final AircraftEngineeringService engineeringService;

    public AircraftEngineeringController(AircraftEngineeringService engineeringService) {
        this.engineeringService = engineeringService;
    }

    @PostMapping("/techlog")
    @Operation(summary = "Log pilot defect report or engineer maintenance action in aircraft TechLog")
    public ResponseEntity<ApiResponse<AircraftTechLogEntryDto>> createTechLogEntry(
            @Valid @RequestBody CreateTechLogEntryRequest request) {
        AircraftTechLogEntryDto entry = engineeringService.createTechLogEntry(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("TechLog entry created", entry));
    }

    @GetMapping("/techlog/aircraft/{aircraftId}")
    @Operation(summary = "Get historical technical log entries for an aircraft tail")
    public ResponseEntity<ApiResponse<List<AircraftTechLogEntryDto>>> getTechLogByAircraft(
            @PathVariable Long aircraftId) {
        List<AircraftTechLogEntryDto> entries = engineeringService.getTechLogByAircraft(aircraftId);
        return ResponseEntity.ok(ApiResponse.ok(entries));
    }

    @GetMapping("/techlog/open-deferrals")
    @Operation(summary = "Get all open Minimum Equipment List (MEL) operational deferrals across fleet")
    public ResponseEntity<ApiResponse<List<AircraftTechLogEntryDto>>> getOpenDeferrals() {
        List<AircraftTechLogEntryDto> deferrals = engineeringService.getOpenDeferrals();
        return ResponseEntity.ok(ApiResponse.ok(deferrals));
    }

    @PutMapping("/techlog/{logNumber}/rectify")
    @Operation(summary = "Sign off and rectify an open MEL deferral with licensed engineer release")
    public ResponseEntity<ApiResponse<AircraftTechLogEntryDto>> closeDeferral(
            @PathVariable String logNumber,
            @RequestParam String correctiveAction,
            @RequestParam String engineerLicense) {
        AircraftTechLogEntryDto entry = engineeringService.closeDeferral(logNumber, correctiveAction, engineerLicense);
        return ResponseEntity.ok(ApiResponse.ok("Deferral rectified and closed", entry));
    }

    @GetMapping("/parts/aircraft/{aircraftId}")
    @Operation(summary = "Get rotable component parts currently installed on an aircraft")
    public ResponseEntity<ApiResponse<List<AircraftRotablePartDto>>> getPartsByAircraft(
            @PathVariable Long aircraftId) {
        List<AircraftRotablePartDto> parts = engineeringService.getPartsByAircraft(aircraftId);
        return ResponseEntity.ok(ApiResponse.ok(parts));
    }

    @GetMapping("/parts/unserviceable")
    @Operation(summary = "Get unserviceable rotable parts quarantined for overhaul")
    public ResponseEntity<ApiResponse<List<AircraftRotablePartDto>>> getUnserviceableParts() {
        List<AircraftRotablePartDto> parts = engineeringService.getUnserviceableParts();
        return ResponseEntity.ok(ApiResponse.ok(parts));
    }
}
