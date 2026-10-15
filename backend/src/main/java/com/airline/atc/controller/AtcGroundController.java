package com.airline.atc.controller;

import com.airline.atc.dto.AcdmMilestoneDto;
import com.airline.atc.dto.AirportSlotAllocationDto;
import com.airline.atc.dto.AirportTaxiwayNodeDto;
import com.airline.atc.dto.ApronMovementClearanceDto;
import com.airline.atc.dto.GroundMovementRadarDto;
import com.airline.atc.dto.IssueClearanceRequest;
import com.airline.atc.dto.UpdateAcdmRequest;
import com.airline.atc.service.AtcGroundService;
import com.airline.common.dto.ApiResponse;
import com.airline.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@RequestMapping("/api/atc")
@Tag(name = "Air Traffic Control (ATC) Ground Movement & Slots", description = "Endpoints for taxiway routing, pushback clearances, A-CDM departure sequencing, and airport slot coordination")
public class AtcGroundController {

    private final AtcGroundService atcGroundService;

    public AtcGroundController(AtcGroundService atcGroundService) {
        this.atcGroundService = atcGroundService;
    }

    @GetMapping("/radar/{airportId}")
    @Operation(summary = "Get real-time airport apron and ground movement radar display")
    public ResponseEntity<ApiResponse<GroundMovementRadarDto>> getGroundRadar(
            @PathVariable Long airportId) {
        GroundMovementRadarDto radar = atcGroundService.getGroundRadar(airportId);
        return ResponseEntity.ok(ApiResponse.ok(radar));
    }

    @GetMapping("/taxiways/{airportId}")
    @Operation(summary = "Get all taxiway surface graph nodes and holding points for an airport")
    public ResponseEntity<ApiResponse<List<AirportTaxiwayNodeDto>>> getTaxiwayNodes(
            @PathVariable Long airportId) {
        List<AirportTaxiwayNodeDto> nodes = atcGroundService.getTaxiwayNodes(airportId);
        return ResponseEntity.ok(ApiResponse.ok(nodes));
    }

    @PostMapping("/clearance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'AIRPORT_DIRECTOR')")
    @Operation(summary = "Issue pushback, taxi, or runway entry clearance to flight crew")
    public ResponseEntity<ApiResponse<ApronMovementClearanceDto>> issueClearance(
            @Valid @RequestBody IssueClearanceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        String controller = principal != null ? principal.getUsername() : "Ground Controller Tower";
        ApronMovementClearanceDto clearance = atcGroundService.issueClearance(request, controller);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Clearance issued successfully", clearance));
    }

    @GetMapping("/clearances/flight/{flightId}")
    @Operation(summary = "Get chronological clearance instructions issued to a flight")
    public ResponseEntity<ApiResponse<List<ApronMovementClearanceDto>>> getClearancesForFlight(
            @PathVariable Long flightId) {
        List<ApronMovementClearanceDto> clearances = atcGroundService.getClearancesForFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(clearances));
    }

    @GetMapping("/acdm/{flightId}")
    @Operation(summary = "Get Airport Collaborative Decision Making (A-CDM) milestones for flight departure sequencing")
    public ResponseEntity<ApiResponse<AcdmMilestoneDto>> getAcdmMilestones(
            @PathVariable Long flightId) {
        AcdmMilestoneDto milestone = atcGroundService.getOrCreateAcdmMilestone(flightId);
        return ResponseEntity.ok(ApiResponse.ok(milestone));
    }

    @PatchMapping("/acdm/{flightId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Update A-CDM milestones (TOBT, TSAT, TTOT, De-icing)")
    public ResponseEntity<ApiResponse<AcdmMilestoneDto>> updateAcdmMilestones(
            @PathVariable Long flightId,
            @RequestBody UpdateAcdmRequest request) {
        AcdmMilestoneDto updated = atcGroundService.updateAcdmMilestones(flightId, request);
        return ResponseEntity.ok(ApiResponse.ok("A-CDM milestones updated", updated));
    }

    @GetMapping("/slots/{airportId}")
    @Operation(summary = "Get IATA airport slot coordination allocations")
    public ResponseEntity<ApiResponse<List<AirportSlotAllocationDto>>> getSlots(
            @PathVariable Long airportId,
            @RequestParam(required = false) String season) {
        List<AirportSlotAllocationDto> slots = atcGroundService.getSlots(airportId, season);
        return ResponseEntity.ok(ApiResponse.ok(slots));
    }
}
