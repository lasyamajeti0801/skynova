package com.airline.payment.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.payment.dto.PaymentDto;
import com.airline.payment.dto.ProcessPaymentRequest;
import com.airline.payment.service.PaymentProcessingService;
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

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Gateway & Transactions", description = "Endpoints for processing passenger payments, idempotency handling, and payment references")
public class PaymentController {

    private final PaymentProcessingService paymentService;

    public PaymentController(PaymentProcessingService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/process")
    @Operation(summary = "Process flight reservation payment with idempotency key")
    public ResponseEntity<ApiResponse<PaymentDto>> processPayment(
            @Valid @RequestBody ProcessPaymentRequest request) {
        PaymentDto payment = paymentService.processPayment(request);
        if ("FAILED".equals(payment.getPaymentStatus().name())) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                    .body(ApiResponse.error("Payment transaction declined"));
        }
        return ResponseEntity.ok(ApiResponse.ok("Payment processed successfully", payment));
    }

    @GetMapping("/{paymentReference}")
    @Operation(summary = "Get payment transaction details by payment reference UUID")
    public ResponseEntity<ApiResponse<PaymentDto>> getPaymentByReference(
            @PathVariable String paymentReference) {
        PaymentDto payment = paymentService.getPaymentByReference(paymentReference);
        return ResponseEntity.ok(ApiResponse.ok(payment));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Get payment associated with a booking ID")
    public ResponseEntity<ApiResponse<PaymentDto>> getPaymentByBooking(
            @PathVariable Long bookingId) {
        PaymentDto payment = paymentService.getPaymentByBookingId(bookingId);
        return ResponseEntity.ok(ApiResponse.ok(payment));
    }
}
