package com.airline.charter.controller;

import com.airline.charter.dto.CharterAircraftDto;
import com.airline.charter.dto.CharterQuoteDto;
import com.airline.charter.dto.RequestCharterQuoteRequest;
import com.airline.charter.service.CharterFlightService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/charter")
@Tag(name = "Private Jet Charter Operations", description = "Endpoints for luxury private jet fleet, instant bespoke charter pricing quotes, and FBO handling")
public class CharterFlightController {

    private final CharterFlightService charterService;

    public CharterFlightController(CharterFlightService charterService) {
        this.charterService = charterService;
    }

    @GetMapping("/fleet")
    @Operation(summary = "Get list of available private charter aircraft fleet")
    public ResponseEntity<ApiResponse<List<CharterAircraftDto>>> getAvailableFleet() {
        List<CharterAircraftDto> fleet = charterService.getAvailableFleet();
        return ResponseEntity.ok(ApiResponse.ok(fleet));
    }

    @PostMapping("/quotes")
    @Operation(summary = "Calculate and issue a bespoke private jet flight quote")
    public ResponseEntity<ApiResponse<CharterQuoteDto>> createQuote(
            @Valid @RequestBody RequestCharterQuoteRequest request) {
        CharterQuoteDto quote = charterService.createQuote(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Charter quotation created successfully", quote));
    }

    @GetMapping("/quotes/{quoteNumber}")
    @Operation(summary = "Retrieve quotation breakdown by quote reference number")
    public ResponseEntity<ApiResponse<CharterQuoteDto>> getQuote(
            @PathVariable String quoteNumber) {
        CharterQuoteDto quote = charterService.getQuoteByNumber(quoteNumber);
        return ResponseEntity.ok(ApiResponse.ok(quote));
    }

    @PostMapping("/quotes/{quoteNumber}/accept")
    @Operation(summary = "Accept charter quotation and confirm aircraft reservation")
    public ResponseEntity<ApiResponse<CharterQuoteDto>> acceptQuote(
            @PathVariable String quoteNumber) {
        CharterQuoteDto quote = charterService.acceptQuote(quoteNumber);
        return ResponseEntity.ok(ApiResponse.ok("Charter flight quotation accepted", quote));
    }

    @GetMapping("/quotes/client")
    @Operation(summary = "Retrieve charter quotes requested by a specific client email")
    public ResponseEntity<ApiResponse<List<CharterQuoteDto>>> getQuotesByClient(
            @RequestParam String email) {
        List<CharterQuoteDto> quotes = charterService.getQuotesByClient(email);
        return ResponseEntity.ok(ApiResponse.ok(quotes));
    }
}
