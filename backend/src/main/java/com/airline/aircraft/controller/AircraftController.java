package com.airline.aircraft.controller;

import com.airline.aircraft.dto.AircraftDto;
import com.airline.aircraft.dto.AircraftModelDto;
import com.airline.aircraft.dto.CreateAircraftModelRequest;
import com.airline.aircraft.dto.CreateAircraftRequest;
import com.airline.aircraft.dto.SeatDto;
import com.airline.aircraft.dto.SeatLayoutGenerationRequest;
import com.airline.aircraft.enums.AircraftStatus;
import com.airline.aircraft.service.AircraftService;
import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/aircraft")
@Tag(name = "Aircraft Fleet & Models", description = "Endpoints for fleet airframes, aircraft models, and cabin seat maps")
public class AircraftController {

    private final AircraftService aircraftService;

    public AircraftController(AircraftService aircraftService) {
        this.aircraftService = aircraftService;
    }

    @GetMapping
    @Operation(summary = "Get paginated fleet inventory across all airlines")
    public ResponseEntity<ApiResponse<PageResponse<AircraftDto>>> getAllAircraft(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "registrationNumber") String sortBy) {
        PageResponse<AircraftDto> response = aircraftService.getAllAircraft(PageRequest.of(page, size, Sort.by(sortBy)));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/airline/{airlineId}")
    @Operation(summary = "List all aircraft belonging to a specific airline")
    public ResponseEntity<ApiResponse<List<AircraftDto>>> getAircraftByAirline(@PathVariable Long airlineId) {
        List<AircraftDto> list = aircraftService.getAircraftByAirline(airlineId);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get aircraft airframe specifications by ID")
    public ResponseEntity<ApiResponse<AircraftDto>> getAircraftById(@PathVariable Long id) {
        AircraftDto aircraft = aircraftService.getAircraftById(id);
        return ResponseEntity.ok(ApiResponse.ok(aircraft));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Register a new aircraft in carrier fleet")
    public ResponseEntity<ApiResponse<AircraftDto>> createAircraft(
            @Valid @RequestBody CreateAircraftRequest request) {
        AircraftDto created = aircraftService.createAircraft(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Aircraft registered successfully", created));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Transition aircraft status (e.g. AVAILABLE, MAINTENANCE, GROUNDED)")
    public ResponseEntity<ApiResponse<AircraftDto>> updateStatus(
            @PathVariable Long id,
            @RequestParam AircraftStatus status) {
        AircraftDto updated = aircraftService.updateAircraftStatus(id, status);
        return ResponseEntity.ok(ApiResponse.ok("Aircraft status updated", updated));
    }

    @GetMapping("/models")
    @Operation(summary = "List certified aircraft models (Boeing, Airbus, etc.)")
    public ResponseEntity<ApiResponse<List<AircraftModelDto>>> getAllModels() {
        List<AircraftModelDto> models = aircraftService.getAllModels();
        return ResponseEntity.ok(ApiResponse.ok(models));
    }

    @PostMapping("/models")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Add an aircraft model blueprint")
    public ResponseEntity<ApiResponse<AircraftModelDto>> createModel(
            @Valid @RequestBody CreateAircraftModelRequest request) {
        AircraftModelDto created = aircraftService.createModel(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Aircraft model created", created));
    }

    @GetMapping("/{id}/seats")
    @Operation(summary = "Get physical cabin seat map layout for an aircraft")
    public ResponseEntity<ApiResponse<List<SeatDto>>> getAircraftSeats(@PathVariable Long id) {
        List<SeatDto> seats = aircraftService.getSeatsByAircraft(id);
        return ResponseEntity.ok(ApiResponse.ok(seats));
    }

    @PostMapping("/seats/generate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AIRLINE_ADMIN')")
    @Operation(summary = "Generate standard multi-class cabin seat map configuration for aircraft")
    public ResponseEntity<ApiResponse<List<SeatDto>>> generateSeatLayout(
            @Valid @RequestBody SeatLayoutGenerationRequest request) {
        List<SeatDto> seats = aircraftService.generateSeatLayout(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Seat layout generated with " + seats.size() + " seats", seats));
    }
}
