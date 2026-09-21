package com.airline.payment.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.payment.dto.InvoiceDto;
import com.airline.payment.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invoices")
@Tag(name = "Invoicing & Fiscal Receipts", description = "Endpoints for fiscal tax invoices, VAT breakdowns, and receipt printing")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/{invoiceNumber}")
    @Operation(summary = "Get fiscal tax invoice by invoice number (e.g. INV-2026-00001)")
    public ResponseEntity<ApiResponse<InvoiceDto>> getInvoiceByNumber(
            @PathVariable String invoiceNumber) {
        InvoiceDto invoice = invoiceService.getInvoiceByNumber(invoiceNumber);
        return ResponseEntity.ok(ApiResponse.ok(invoice));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Get tax invoice associated with a booking ID")
    public ResponseEntity<ApiResponse<InvoiceDto>> getInvoiceByBooking(
            @PathVariable Long bookingId) {
        InvoiceDto invoice = invoiceService.getInvoiceByBookingId(bookingId);
        return ResponseEntity.ok(ApiResponse.ok(invoice));
    }
}
