package com.airline.booking.controller;

import com.airline.booking.dto.LockSeatRequest;
import com.airline.booking.dto.LockSeatResponse;
import com.airline.booking.dto.SeatMapItemDto;
import com.airline.booking.service.SeatSelectionService;
import com.airline.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
@Tag(name = "Seat Selection & Concurrency Locking", description = "Endpoints for fetching live seat maps, acquiring temporary seat locks, and preventing double-booking")
public class SeatSelectionController {

    private final SeatSelectionService seatSelectionService;

    public SeatSelectionController(SeatSelectionService seatSelectionService) {
        this.seatSelectionService = seatSelectionService;
    }

    @GetMapping("/flight/{flightId}")
    @Operation(summary = "Get real-time seat map layout with available, locked, and occupied status")
    public ResponseEntity<ApiResponse<List<SeatMapItemDto>>> getSeatMap(@PathVariable Long flightId) {
        List<SeatMapItemDto> seatMap = seatSelectionService.getSeatMapForFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(seatMap));
    }

    @PostMapping("/lock")
    @Operation(summary = "Acquire a 10-minute pessimistic temporary lock on a seat")
    public ResponseEntity<ApiResponse<LockSeatResponse>> lockSeat(
            @Valid @RequestBody LockSeatRequest request) {
        LockSeatResponse response = seatSelectionService.lockSeat(request);
        return ResponseEntity.ok(ApiResponse.ok(response.getMessage(), response));
    }

    @DeleteMapping("/flight/{flightId}/seat/{seatId}/lock")
    @Operation(summary = "Explicitly release a held seat lock")
    public ResponseEntity<ApiResponse<Void>> releaseLock(
            @PathVariable Long flightId,
            @PathVariable Long seatId) {
        seatSelectionService.releaseSeatLock(flightId, seatId);
        return ResponseEntity.ok(ApiResponse.ok("Seat lock released", null));
    }
}
