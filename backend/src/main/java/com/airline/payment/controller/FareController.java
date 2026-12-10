package com.airline.payment.controller;

import com.airline.aircraft.enums.CabinClass;
import com.airline.common.dto.ApiResponse;
import com.airline.payment.dto.PriceBreakdownDto;
import com.airline.payment.service.FareEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fares")
@Tag(name = "Fare & Pricing Engine", description = "Endpoints for dynamic fare computation, fuel surcharges, and tax calculations")
public class FareController {

    private final FareEngineService fareEngineService;

    public FareController(FareEngineService fareEngineService) {
        this.fareEngineService = fareEngineService;
    }

    @GetMapping("/calculate")
    @Operation(summary = "Calculate itemized fare breakdown (base, fuel surcharge, airport tax, VAT, discounts)")
    public ResponseEntity<ApiResponse<PriceBreakdownDto>> calculateFare(
            @RequestParam Long flightId,
            @RequestParam(defaultValue = "ECONOMY") CabinClass cabinClass,
            @RequestParam(defaultValue = "1") int passengers,
            @RequestParam(required = false) List<Long> seatIds,
            @RequestParam(required = false) String couponCode) {
        PriceBreakdownDto breakdown = fareEngineService.calculateFare(
                flightId, cabinClass, passengers, seatIds, couponCode);
        return ResponseEntity.ok(ApiResponse.ok(breakdown));
    }
}
