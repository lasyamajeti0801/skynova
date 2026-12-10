package com.airline.dispatch.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.dispatch.dto.AviationWeatherReportDto;
import com.airline.dispatch.dto.DispatchBriefingPackageDto;
import com.airline.dispatch.dto.GenerateOfpRequest;
import com.airline.dispatch.dto.NotamAdvisoryDto;
import com.airline.dispatch.dto.OperationalFlightPlanDto;
import com.airline.dispatch.service.DispatchService;
import com.airline.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dispatch")
@Tag(name = "Flight Operations Dispatch & Aviation Weather", description = "Endpoints for Operational Flight Plans (OFP), Critical Fuel (ICAO Annex 6), ETOPS, METAR/TAF weather, and NOTAM advisories")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping("/ofp")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Generate and file Operational Flight Plan (OFP) with critical fuel calculation")
    public ResponseEntity<ApiResponse<OperationalFlightPlanDto>> generateOfp(
            @Valid @RequestBody GenerateOfpRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        String dispatcher = principal != null ? principal.getUsername() : "Senior Flight Dispatcher";
        OperationalFlightPlanDto ofp = dispatchService.generateOfp(request, dispatcher);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Operational Flight Plan generated successfully", ofp));
    }

    @GetMapping("/ofp/{flightId}")
    @Operation(summary = "Get active Operational Flight Plan for a flight")
    public ResponseEntity<ApiResponse<OperationalFlightPlanDto>> getOfpByFlight(
            @PathVariable Long flightId) {
        OperationalFlightPlanDto ofp = dispatchService.getOfpByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(ofp));
    }

    @PostMapping("/ofp/{flightId}/sign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'FLIGHT_OPS_MANAGER', 'CREW_PILOT')")
    @Operation(summary = "Pilot-in-Command electronic signature accepting OFP and fuel load")
    public ResponseEntity<ApiResponse<OperationalFlightPlanDto>> signOfp(
            @PathVariable Long flightId,
            @RequestParam(required = false) String captainName,
            @AuthenticationPrincipal UserPrincipal principal) {
        String name = captainName != null ? captainName : (principal != null ? principal.getUsername() : "Capt. PIC");
        OperationalFlightPlanDto signed = dispatchService.signOfpAsCaptain(flightId, name);
        return ResponseEntity.ok(ApiResponse.ok("OFP electronically signed and accepted", signed));
    }

    @GetMapping("/briefing/{flightId}")
    @Operation(summary = "Get integrated pre-flight briefing package (OFP, En-route waypoints, METAR weather, NOTAMs)")
    public ResponseEntity<ApiResponse<DispatchBriefingPackageDto>> getBriefingPackage(
            @PathVariable Long flightId) {
        DispatchBriefingPackageDto pkg = dispatchService.getBriefingPackage(flightId);
        return ResponseEntity.ok(ApiResponse.ok(pkg));
    }

    @GetMapping("/weather/{airportIata}")
    @Operation(summary = "Get latest decoded METAR aviation weather report for an airport")
    public ResponseEntity<ApiResponse<AviationWeatherReportDto>> getLatestWeather(
            @PathVariable String airportIata) {
        AviationWeatherReportDto wx = dispatchService.getLatestWeather(airportIata.toUpperCase());
        return ResponseEntity.ok(ApiResponse.ok(wx));
    }

    @GetMapping("/notams/{airportIata}")
    @Operation(summary = "Get active Notice to Air Missions (NOTAMs) for an airport")
    public ResponseEntity<ApiResponse<List<NotamAdvisoryDto>>> getNotams(
            @PathVariable String airportIata) {
        List<NotamAdvisoryDto> notams = dispatchService.getNotams(airportIata.toUpperCase());
        return ResponseEntity.ok(ApiResponse.ok(notams));
    }
}
