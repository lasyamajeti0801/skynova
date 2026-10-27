package com.airline.sustainability.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.sustainability.dto.CarbonOffsetProjectDto;
import com.airline.sustainability.dto.FlightEmissionsCorsiaRecordDto;
import com.airline.sustainability.dto.RecordFlightEmissionsRequest;
import com.airline.sustainability.dto.SafFuelDepotDto;
import com.airline.sustainability.service.SustainabilitySafService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sustainability")
@Tag(name = "Green Aviation & Sustainability (SAF)", description = "Endpoints for Sustainable Aviation Fuel (SAF) depots, ICAO CORSIA emissions accounting, and certified carbon offsets")
public class SustainabilitySafController {

    private final SustainabilitySafService sustainabilityService;

    public SustainabilitySafController(SustainabilitySafService sustainabilityService) {
        this.sustainabilityService = sustainabilityService;
    }

    @GetMapping("/saf/depots/{airportId}")
    @Operation(summary = "Get airport Sustainable Aviation Fuel (SAF) storage tanks and blend percentages")
    public ResponseEntity<ApiResponse<List<SafFuelDepotDto>>> getSafDepots(
            @PathVariable Long airportId) {
        List<SafFuelDepotDto> depots = sustainabilityService.getDepotsByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(depots));
    }

    @PostMapping("/emissions")
    @Operation(summary = "Record flight fuel consumption, calculate net CO2, and verify CORSIA compliance")
    public ResponseEntity<ApiResponse<FlightEmissionsCorsiaRecordDto>> recordFlightEmissions(
            @Valid @RequestBody RecordFlightEmissionsRequest request) {
        FlightEmissionsCorsiaRecordDto record = sustainabilityService.recordFlightEmissions(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Flight emissions ledger updated", record));
    }

    @GetMapping("/emissions/flight/{flightId}")
    @Operation(summary = "Retrieve environmental emissions ledger and SAF savings for a flight")
    public ResponseEntity<ApiResponse<FlightEmissionsCorsiaRecordDto>> getEmissionsByFlight(
            @PathVariable Long flightId) {
        FlightEmissionsCorsiaRecordDto record = sustainabilityService.getEmissionsRecordByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(record));
    }

    @GetMapping("/offsets/projects")
    @Operation(summary = "List certified high-integrity carbon offset projects (Verra VCS / Gold Standard)")
    public ResponseEntity<ApiResponse<List<CarbonOffsetProjectDto>>> getOffsetProjects() {
        List<CarbonOffsetProjectDto> projects = sustainabilityService.getActiveOffsetProjects();
        return ResponseEntity.ok(ApiResponse.ok(projects));
    }
}
