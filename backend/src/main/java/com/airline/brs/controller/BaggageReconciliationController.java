package com.airline.brs.controller;

import com.airline.brs.dto.BaggageTrackingScanEventDto;
import com.airline.brs.dto.RecordBaggageScanRequest;
import com.airline.brs.dto.SecurityScreeningLaneDto;
import com.airline.brs.service.BaggageReconciliationService;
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
@RequestMapping("/api/brs")
@Tag(name = "Baggage Reconciliation System (BRS - IATA Res 753)", description = "Endpoints for end-to-end baggage tracking milestones, EDS screening, and ramp loading reconciliation")
public class BaggageReconciliationController {

    private final BaggageReconciliationService brsService;

    public BaggageReconciliationController(BaggageReconciliationService brsService) {
        this.brsService = brsService;
    }

    @PostMapping("/scan")
    @Operation(summary = "Record baggage tracking barcode/RFID scan at reconciliation checkpoint")
    public ResponseEntity<ApiResponse<BaggageTrackingScanEventDto>> recordScan(
            @Valid @RequestBody RecordBaggageScanRequest request) {
        BaggageTrackingScanEventDto event = brsService.recordScan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Baggage scan recorded", event));
    }

    @GetMapping("/history/{baggageId}")
    @Operation(summary = "Get full chronological scan history and checkpoint timeline for a bag")
    public ResponseEntity<ApiResponse<List<BaggageTrackingScanEventDto>>> getHistory(
            @PathVariable Long baggageId) {
        List<BaggageTrackingScanEventDto> history = brsService.getScanHistoryByBaggage(baggageId);
        return ResponseEntity.ok(ApiResponse.ok(history));
    }

    @GetMapping("/lanes/{airportId}")
    @Operation(summary = "Get active airport EDS security screening lanes and tomography throughput")
    public ResponseEntity<ApiResponse<List<SecurityScreeningLaneDto>>> getScreeningLanes(
            @PathVariable Long airportId) {
        List<SecurityScreeningLaneDto> lanes = brsService.getScreeningLanesByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(lanes));
    }
}
