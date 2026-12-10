package com.airline.baggage.controller;

import com.airline.baggage.dto.FilePirClaimRequest;
import com.airline.baggage.dto.LostLuggageClaimDto;
import com.airline.baggage.dto.UpdatePirStatusRequest;
import com.airline.baggage.service.LostLuggageService;
import com.airline.common.dto.ApiResponse;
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
@RequestMapping("/api/lost-luggage")
@Tag(name = "Lost Luggage & PIR Claims", description = "Endpoints for Property Irregularity Reports (PIR), bag tracing, and compensation claims")
public class LostLuggageController {

    private final LostLuggageService lostLuggageService;

    public LostLuggageController(LostLuggageService lostLuggageService) {
        this.lostLuggageService = lostLuggageService;
    }

    @PostMapping("/claim")
    @Operation(summary = "File Property Irregularity Report (PIR) for mishandled or lost baggage")
    public ResponseEntity<ApiResponse<LostLuggageClaimDto>> fileClaim(
            @Valid @RequestBody FilePirClaimRequest request) {
        LostLuggageClaimDto claim = lostLuggageService.fileClaim(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Lost luggage report filed successfully", claim));
    }

    @PutMapping("/claim/{pirReference}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GROUND_STAFF', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Update PIR claim status and settlement compensation amount")
    public ResponseEntity<ApiResponse<LostLuggageClaimDto>> updateClaim(
            @PathVariable String pirReference,
            @Valid @RequestBody UpdatePirStatusRequest request) {
        LostLuggageClaimDto updated = lostLuggageService.updateClaimStatus(pirReference, request);
        return ResponseEntity.ok(ApiResponse.ok("PIR claim status updated", updated));
    }

    @GetMapping("/claim/{pirReference}")
    @Operation(summary = "Get Property Irregularity Report details by PIR reference (e.g. LHR-SF-10023)")
    public ResponseEntity<ApiResponse<LostLuggageClaimDto>> getClaim(
            @PathVariable String pirReference) {
        LostLuggageClaimDto claim = lostLuggageService.getClaimByReference(pirReference);
        return ResponseEntity.ok(ApiResponse.ok(claim));
    }

    @GetMapping("/booking/{pnr}")
    @Operation(summary = "Get all PIR claims associated with a reservation PNR")
    public ResponseEntity<ApiResponse<List<LostLuggageClaimDto>>> getClaimsByBooking(
            @PathVariable String pnr) {
        List<LostLuggageClaimDto> claims = lostLuggageService.getClaimsByBooking(pnr);
        return ResponseEntity.ok(ApiResponse.ok(claims));
    }
}
