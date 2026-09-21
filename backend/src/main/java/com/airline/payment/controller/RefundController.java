package com.airline.payment.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.payment.dto.RefundDto;
import com.airline.payment.dto.RefundRequest;
import com.airline.payment.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/refunds")
@Tag(name = "Refunds & Cancellation Claims", description = "Endpoints for computing scaled refund policies and issuing payment reversals")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping("/process")
    @Operation(summary = "Process ticket cancellation and issue scaled refund")
    public ResponseEntity<ApiResponse<RefundDto>> processRefund(
            @Valid @RequestBody RefundRequest request) {
        RefundDto refund = refundService.processRefund(request);
        return ResponseEntity.ok(ApiResponse.ok("Refund processed successfully", refund));
    }

    @GetMapping("/quote/{bookingId}")
    @Operation(summary = "Get instant refund quote and cancellation penalty preview for a booking")
    public ResponseEntity<ApiResponse<RefundDto>> getRefundQuote(@PathVariable Long bookingId) {
        RefundDto quote = refundService.calculateRefundQuote(bookingId);
        return ResponseEntity.ok(ApiResponse.ok(quote));
    }

    @GetMapping("/{refundReference}")
    @Operation(summary = "Get refund claim details by reference UUID")
    public ResponseEntity<ApiResponse<RefundDto>> getRefundByReference(
            @PathVariable String refundReference) {
        RefundDto refund = refundService.getRefundByReference(refundReference);
        return ResponseEntity.ok(ApiResponse.ok(refund));
    }
}
