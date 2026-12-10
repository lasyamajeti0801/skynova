package com.airline.checkin.controller;

import com.airline.checkin.dto.BoardingManifestDto;
import com.airline.checkin.dto.GateScanRequest;
import com.airline.checkin.dto.GateScanResponse;
import com.airline.checkin.service.GateBoardingService;
import com.airline.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gate-boarding")
@Tag(name = "Gate Scanning & Boarding Manifest", description = "Endpoints for gate agents to scan boarding passes and reconcile flight passenger manifests")
public class GateBoardingController {

    private final GateBoardingService gateBoardingService;

    public GateBoardingController(GateBoardingService gateBoardingService) {
        this.gateBoardingService = gateBoardingService;
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GROUND_STAFF', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Scan and validate boarding pass barcode at departure gate")
    public ResponseEntity<ApiResponse<GateScanResponse>> scanBoardingPass(
            @Valid @RequestBody GateScanRequest request) {
        GateScanResponse response = gateBoardingService.scanBoardingPass(request);
        return ResponseEntity.ok(ApiResponse.ok(response.getMessage(), response));
    }

    @GetMapping("/manifest/{flightId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GROUND_STAFF', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Get live passenger boarding reconciliation manifest (checked-in vs boarded)")
    public ResponseEntity<ApiResponse<BoardingManifestDto>> getBoardingManifest(
            @PathVariable Long flightId) {
        BoardingManifestDto manifest = gateBoardingService.getBoardingManifest(flightId);
        return ResponseEntity.ok(ApiResponse.ok(manifest));
    }
}
