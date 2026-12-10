package com.airline.ramp.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.ramp.dto.AircraftDeicingLogDto;
import com.airline.ramp.dto.AircraftTurnaroundScheduleDto;
import com.airline.ramp.dto.GroundSupportEquipmentDto;
import com.airline.ramp.dto.RecordDeicingRequest;
import com.airline.ramp.dto.UpdateTurnaroundMilestoneRequest;
import com.airline.ramp.service.RampTurnaroundService;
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
@RequestMapping("/api/ramp")
@Tag(name = "Aircraft Turnaround & Ramp Operations", description = "Endpoints for Precision Time Schedule (PTS) turnaround milestones, GSE fleet telematics, and winter de-icing holdover logs")
public class RampTurnaroundController {

    private final RampTurnaroundService rampService;

    public RampTurnaroundController(RampTurnaroundService rampService) {
        this.rampService = rampService;
    }

    @GetMapping("/turnaround/{flightId}")
    @Operation(summary = "Get or initialize flight turnaround precision time schedule and milestone progress")
    public ResponseEntity<ApiResponse<AircraftTurnaroundScheduleDto>> getTurnaround(
            @PathVariable Long flightId) {
        AircraftTurnaroundScheduleDto turnaround = rampService.getOrCreateTurnaround(flightId);
        return ResponseEntity.ok(ApiResponse.ok(turnaround));
    }

    @PutMapping("/turnaround/milestones")
    @Operation(summary = "Update turnaround milestones (debark, refuel, catering, clean, baggage, boarding)")
    public ResponseEntity<ApiResponse<AircraftTurnaroundScheduleDto>> updateMilestones(
            @Valid @RequestBody UpdateTurnaroundMilestoneRequest request) {
        AircraftTurnaroundScheduleDto updated = rampService.updateMilestone(request);
        return ResponseEntity.ok(ApiResponse.ok("Turnaround milestones updated", updated));
    }

    @GetMapping("/gse/{airportId}")
    @Operation(summary = "Get Ground Support Equipment (GSE) fleet status and telematics for an airport")
    public ResponseEntity<ApiResponse<List<GroundSupportEquipmentDto>>> getGse(
            @PathVariable Long airportId) {
        List<GroundSupportEquipmentDto> gse = rampService.getGseByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(gse));
    }

    @PutMapping("/gse/assign")
    @Operation(summary = "Dispatch or assign GSE equipment to an aircraft gate")
    public ResponseEntity<ApiResponse<GroundSupportEquipmentDto>> assignGse(
            @RequestParam String gseCode,
            @RequestParam(required = false) String gate) {
        GroundSupportEquipmentDto gse = rampService.assignGseToGate(gseCode, gate);
        return ResponseEntity.ok(ApiResponse.ok("GSE dispatched to gate", gse));
    }

    @PostMapping("/deicing")
    @Operation(summary = "Record aircraft de-icing/anti-icing treatment and calculate Holdover Time (HOT)")
    public ResponseEntity<ApiResponse<AircraftDeicingLogDto>> recordDeicing(
            @Valid @RequestBody RecordDeicingRequest request) {
        AircraftDeicingLogDto log = rampService.recordDeicing(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("De-icing treatment logged successfully", log));
    }

    @GetMapping("/deicing/{flightId}")
    @Operation(summary = "Retrieve winter operations de-icing and anti-icing logs for a flight")
    public ResponseEntity<ApiResponse<List<AircraftDeicingLogDto>>> getDeicingLogs(
            @PathVariable Long flightId) {
        List<AircraftDeicingLogDto> logs = rampService.getDeicingLogsByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }
}
