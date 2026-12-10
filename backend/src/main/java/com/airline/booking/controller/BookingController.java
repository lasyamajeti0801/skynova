package com.airline.booking.controller;

import com.airline.booking.dto.BookingDetailDto;
import com.airline.booking.dto.BookingDto;
import com.airline.booking.dto.CreateBookingRequest;
import com.airline.booking.service.BookingService;
import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
import com.airline.common.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Passenger Reservations & PNR", description = "Endpoints for reserving flights, passenger manifest, and PNR lookups")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @Operation(summary = "Initiate a new flight reservation with passenger manifest and temporary seat lock")
    public ResponseEntity<ApiResponse<BookingDto>> createBooking(
            @Valid @RequestBody CreateBookingRequest request) {
        Long userId = SecurityUtils.getCurrentUserId().orElse(null);
        BookingDto created = bookingService.createBooking(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Reservation created successfully with PNR " + created.getPnr(), created));
    }

    @GetMapping("/{pnr}")
    @Operation(summary = "Retrieve complete booking and passenger manifest by 6-character PNR (e.g. KL82M9)")
    public ResponseEntity<ApiResponse<BookingDetailDto>> getBookingByPnr(@PathVariable String pnr) {
        BookingDetailDto booking = bookingService.getBookingByPnr(pnr);
        return ResponseEntity.ok(ApiResponse.ok(booking));
    }

    @GetMapping("/my-bookings")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current authenticated traveler's historical and upcoming bookings")
    public ResponseEntity<ApiResponse<PageResponse<BookingDto>>> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("Authentication required"));
        PageResponse<BookingDto> response = bookingService.getUserBookings(
                userId, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/{pnr}/confirm")
    @Operation(summary = "Confirm reservation and convert seat lock to confirmed seat ticket")
    public ResponseEntity<ApiResponse<BookingDto>> confirmBooking(@PathVariable String pnr) {
        BookingDto confirmed = bookingService.confirmBooking(pnr);
        return ResponseEntity.ok(ApiResponse.ok("Booking " + pnr + " confirmed successfully", confirmed));
    }

    @PostMapping("/{pnr}/cancel")
    @Operation(summary = "Cancel booking, release seat allocations, and restore flight seat inventory")
    public ResponseEntity<ApiResponse<BookingDto>> cancelBooking(
            @PathVariable String pnr,
            @RequestParam(defaultValue = "Customer requested cancellation") String reason) {
        BookingDto cancelled = bookingService.cancelBooking(pnr, reason);
        return ResponseEntity.ok(ApiResponse.ok("Booking " + pnr + " cancelled successfully", cancelled));
    }
}
