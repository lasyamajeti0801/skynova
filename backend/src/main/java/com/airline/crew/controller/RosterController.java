package com.airline.crew.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.crew.dto.AssignCrewRequest;
import com.airline.crew.dto.FtlComplianceResultDto;
import com.airline.crew.dto.RosterAssignmentDto;
import com.airline.crew.service.CrewRosteringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roster")
@Tag(name = "Flight Crew Rostering & FTL", description = "Endpoints for assigning crew to flights and validating FAA/EASA duty limits")
public class RosterController {

    private final CrewRosteringService crewService;

    public RosterController(CrewRosteringService crewService) {
        this.crewService = crewService;
    }

    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Assign a crew member to a flight sector with FAA/EASA FTL validation")
    public ResponseEntity<ApiResponse<RosterAssignmentDto>> assignCrew(
            @Valid @RequestBody AssignCrewRequest request) {
        RosterAssignmentDto assignment = crewService.assignCrewToFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Crew member rostered to flight successfully", assignment));
    }

    @GetMapping("/flight/{flightId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'GROUND_STAFF')")
    @Operation(summary = "Get full crew manifest roster assigned to a specific flight")
    public ResponseEntity<ApiResponse<List<RosterAssignmentDto>>> getRosterByFlight(
            @PathVariable Long flightId) {
        List<RosterAssignmentDto> list = crewService.getRosterByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/crew/{crewMemberId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'GROUND_STAFF')")
    @Operation(summary = "Get flight roster schedule for an individual crew member")
    public ResponseEntity<ApiResponse<List<RosterAssignmentDto>>> getRosterByCrewMember(
            @PathVariable Long crewMemberId) {
        List<RosterAssignmentDto> list = crewService.getRosterByCrewMember(crewMemberId);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/check-ftl")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Pre-flight validation check of FAA/EASA Flight Time Limitations and rest periods")
    public ResponseEntity<ApiResponse<FtlComplianceResultDto>> checkFtl(
            @RequestParam Long crewMemberId,
            @RequestParam Long flightId) {
        FtlComplianceResultDto result = crewService.checkFtlCompliance(crewMemberId, flightId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
