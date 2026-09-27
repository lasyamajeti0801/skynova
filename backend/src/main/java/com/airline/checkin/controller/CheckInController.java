package com.airline.checkin.controller;

import com.airline.checkin.dto.BoardingPassDto;
import com.airline.checkin.dto.CheckInRequest;
import com.airline.checkin.dto.CheckInResponseDto;
import com.airline.checkin.service.CheckInService;
import com.airline.common.dto.ApiResponse;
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
@RequestMapping("/api/checkin")
@Tag(name = "Web & Kiosk Check-In", description = "Endpoints for traveler check-in, baggage declaration, and boarding pass issuance")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping
    @Operation(summary = "Check in passenger for flight, confirm seat assignment, and generate boarding pass")
    public ResponseEntity<ApiResponse<CheckInResponseDto>> checkIn(
            @Valid @RequestBody CheckInRequest request) {
        CheckInResponseDto response = checkInService.checkInPassenger(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Passenger checked in successfully", response));
    }

    @GetMapping("/booking/{pnr}")
    @Operation(summary = "Get all issued boarding passes for a confirmed reservation PNR")
    public ResponseEntity<ApiResponse<List<BoardingPassDto>>> getBookingBoardingPasses(
            @PathVariable String pnr) {
        List<BoardingPassDto> passes = checkInService.getBoardingPassesForBooking(pnr);
        return ResponseEntity.ok(ApiResponse.ok(passes));
    }
}
