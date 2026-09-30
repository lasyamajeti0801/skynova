package com.airline.baggage.controller;

import com.airline.baggage.dto.BaggageItemDto;
import com.airline.baggage.dto.BaggageTrackingDto;
import com.airline.baggage.dto.RegisterBaggageRequest;
import com.airline.baggage.dto.ScanBaggageRequest;
import com.airline.baggage.service.BaggageHandlingService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/baggage")
@Tag(name = "Baggage Handling & RFID", description = "Endpoints for baggage acceptance, automated sorting, hold stowage, and passenger tracking")
public class BaggageController {

    private final BaggageHandlingService baggageService;

    public BaggageController(BaggageHandlingService baggageService) {
        this.baggageService = baggageService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register checked baggage item, generate 10-digit IATA tag, and encode RFID EPC")
    public ResponseEntity<ApiResponse<BaggageItemDto>> registerBaggage(
            @Valid @RequestBody RegisterBaggageRequest request) {
        BaggageItemDto item = baggageService.registerBaggage(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Baggage registered successfully", item));
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GROUND_STAFF', 'RAMP_AGENT', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Scan baggage item at sorting matrix, ramp apron, or arrival carousel")
    public ResponseEntity<ApiResponse<BaggageItemDto>> scanBaggage(
            @Valid @RequestBody ScanBaggageRequest request) {
        BaggageItemDto item = baggageService.scanBaggage(request);
        return ResponseEntity.ok(ApiResponse.ok("Baggage scan recorded", item));
    }

    @GetMapping("/track/{tagNumber}")
    @Operation(summary = "Track real-time baggage milestone progress and audit scan history by 10-digit tag number")
    public ResponseEntity<ApiResponse<BaggageTrackingDto>> trackBaggage(
            @PathVariable String tagNumber) {
        BaggageTrackingDto tracking = baggageService.trackBaggageByTag(tagNumber);
        return ResponseEntity.ok(ApiResponse.ok(tracking));
    }

    @GetMapping("/booking/{pnr}")
    @Operation(summary = "Get all baggage items associated with a reservation PNR")
    public ResponseEntity<ApiResponse<List<BaggageItemDto>>> getBaggageByPnr(
            @PathVariable String pnr) {
        List<BaggageItemDto> items = baggageService.getBaggageByPnr(pnr);
        return ResponseEntity.ok(ApiResponse.ok(items));
    }

    @GetMapping("/flight/{flightId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GROUND_STAFF', 'RAMP_AGENT', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Get all baggage manifest items loaded on a specific flight")
    public ResponseEntity<ApiResponse<List<BaggageItemDto>>> getBaggageByFlight(
            @PathVariable Long flightId) {
        List<BaggageItemDto> items = baggageService.getBaggageByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
}
