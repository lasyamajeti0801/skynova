package com.airline.baggage.controller;

import com.airline.baggage.dto.CargoHoldWeightBalanceDto;
import com.airline.baggage.service.WeightAndBalanceService;
import com.airline.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/weight-balance")
@Tag(name = "Weight & Balance Center of Gravity", description = "Endpoints for computing aircraft hold distribution, cargo trim limits, and departure clearance")
public class WeightBalanceController {

    private final WeightAndBalanceService weightBalanceService;

    public WeightBalanceController(WeightAndBalanceService weightBalanceService) {
        this.weightBalanceService = weightBalanceService;
    }

    @GetMapping("/flight/{flightId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'RAMP_AGENT', 'FLIGHT_OPS_MANAGER')")
    @Operation(summary = "Calculate real-time aircraft payload, cargo hold distribution, and CG % MAC balance")
    public ResponseEntity<ApiResponse<CargoHoldWeightBalanceDto>> calculateWeightBalance(
            @PathVariable Long flightId) {
        CargoHoldWeightBalanceDto result = weightBalanceService.calculateWeightAndBalance(flightId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
