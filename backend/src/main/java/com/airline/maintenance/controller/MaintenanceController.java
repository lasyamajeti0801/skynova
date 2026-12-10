package com.airline.maintenance.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.maintenance.dto.AirworthinessCheckResultDto;
import com.airline.maintenance.dto.CloseMaintenanceLogRequest;
import com.airline.maintenance.dto.CreateMaintenanceLogRequest;
import com.airline.maintenance.dto.MaintenanceLogDto;
import com.airline.maintenance.service.AircraftMaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@Tag(name = "Aircraft Maintenance & Airworthiness", description = "Endpoints for Technical Pilot Logbooks (TLB), checks, snags, MEL deferrals, and grounding locks")
public class MaintenanceController {

    private final AircraftMaintenanceService maintenanceService;

    public MaintenanceController(AircraftMaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @PostMapping("/logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'MAINTENANCE_STAFF')")
    @Operation(summary = "File a pilot logbook defect report (TLB) or open a scheduled maintenance check")
    public ResponseEntity<ApiResponse<MaintenanceLogDto>> createLog(
            @Valid @RequestBody CreateMaintenanceLogRequest request) {
        MaintenanceLogDto log = maintenanceService.createLog(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Maintenance log created successfully", log));
    }

    @PutMapping("/logs/{logNumber}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'MAINTENANCE_STAFF')")
    @Operation(summary = "Certify defect rectification or record MEL deferral by licensed maintenance engineer")
    public ResponseEntity<ApiResponse<MaintenanceLogDto>> closeLog(
            @PathVariable String logNumber,
            @Valid @RequestBody CloseMaintenanceLogRequest request) {
        MaintenanceLogDto log = maintenanceService.closeLog(logNumber, request);
        return ResponseEntity.ok(ApiResponse.ok("Maintenance log updated and certified", log));
    }

    @GetMapping("/logs/{logNumber}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'MAINTENANCE_STAFF')")
    @Operation(summary = "Get maintenance log details by log number")
    public ResponseEntity<ApiResponse<MaintenanceLogDto>> getLogByNumber(
            @PathVariable String logNumber) {
        MaintenanceLogDto log = maintenanceService.getLogByNumber(logNumber);
        return ResponseEntity.ok(ApiResponse.ok(log));
    }

    @GetMapping("/aircraft/{aircraftId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'MAINTENANCE_STAFF')")
    @Operation(summary = "Get all technical logbook entries and maintenance history for an aircraft")
    public ResponseEntity<ApiResponse<List<MaintenanceLogDto>>> getLogsByAircraft(
            @PathVariable Long aircraftId) {
        List<MaintenanceLogDto> list = maintenanceService.getLogsByAircraft(aircraftId);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/airworthiness/{aircraftId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'MAINTENANCE_STAFF', 'RAMP_AGENT')")
    @Operation(summary = "Check aircraft airworthiness status and active grounding defects before flight release")
    public ResponseEntity<ApiResponse<AirworthinessCheckResultDto>> checkAirworthiness(
            @PathVariable Long aircraftId) {
        AirworthinessCheckResultDto result = maintenanceService.checkAircraftAirworthiness(aircraftId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
