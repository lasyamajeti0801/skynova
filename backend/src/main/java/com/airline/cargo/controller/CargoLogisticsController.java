package com.airline.cargo.controller;

import com.airline.cargo.dto.AirWaybillDto;
import com.airline.cargo.dto.AssignCargoToUldRequest;
import com.airline.cargo.dto.CargoUldManifestItemDto;
import com.airline.cargo.dto.CreateAirWaybillRequest;
import com.airline.cargo.dto.UnitLoadDeviceDto;
import com.airline.cargo.enums.AwbStatus;
import com.airline.cargo.service.CargoLogisticsService;
import com.airline.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cargo")
@Tag(name = "Air Cargo Logistics & ULD Manifests", description = "Endpoints for IATA Air Waybill (AWB) freight forwarding, Unit Load Device (ULD) container tracking, and loading manifests")
public class CargoLogisticsController {

    private final CargoLogisticsService cargoService;

    public CargoLogisticsController(CargoLogisticsService cargoService) {
        this.cargoService = cargoService;
    }

    @PostMapping("/awb")
    @Operation(summary = "Book and generate a new 11-digit IATA Air Waybill (AWB)")
    public ResponseEntity<ApiResponse<AirWaybillDto>> bookAirWaybill(
            @Valid @RequestBody CreateAirWaybillRequest request) {
        AirWaybillDto awb = cargoService.bookAirWaybill(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Air Waybill booked successfully", awb));
    }

    @GetMapping("/awb/{awbNumber}")
    @Operation(summary = "Track Air Waybill shipment status, weight and routing by AWB number")
    public ResponseEntity<ApiResponse<AirWaybillDto>> getAwbByNumber(
            @PathVariable String awbNumber) {
        AirWaybillDto awb = cargoService.getAwbByNumber(awbNumber);
        return ResponseEntity.ok(ApiResponse.ok(awb));
    }

    @GetMapping("/awb/flight/{flightId}")
    @Operation(summary = "List all Air Waybills scheduled for a specific flight")
    public ResponseEntity<ApiResponse<List<AirWaybillDto>>> getAwbsByFlight(
            @PathVariable Long flightId) {
        List<AirWaybillDto> awbs = cargoService.getAwbsByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(awbs));
    }

    @GetMapping("/ulds/airport/{airportId}")
    @Operation(summary = "Get list of Unit Load Devices (containers & pallets) at an airport cargo station")
    public ResponseEntity<ApiResponse<List<UnitLoadDeviceDto>>> getUldsByAirport(
            @PathVariable Long airportId) {
        List<UnitLoadDeviceDto> ulds = cargoService.getUldsByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(ulds));
    }

    @PostMapping("/ulds/load")
    @Operation(summary = "Load freight shipment into ULD container with weight and position validation")
    public ResponseEntity<ApiResponse<CargoUldManifestItemDto>> loadCargoIntoUld(
            @Valid @RequestBody AssignCargoToUldRequest request) {
        CargoUldManifestItemDto item = cargoService.loadAwbIntoUld(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Cargo loaded into ULD container successfully", item));
    }

    @GetMapping("/ulds/{uldId}/manifest")
    @Operation(summary = "Get complete cargo manifest items and weight distribution inside a ULD")
    public ResponseEntity<ApiResponse<List<CargoUldManifestItemDto>>> getUldManifest(
            @PathVariable Long uldId) {
        List<CargoUldManifestItemDto> items = cargoService.getUldManifest(uldId);
        return ResponseEntity.ok(ApiResponse.ok(items));
    }

    @PutMapping("/awb/{awbId}/status")
    @Operation(summary = "Update Air Waybill supply chain milestone status")
    public ResponseEntity<ApiResponse<AirWaybillDto>> updateAwbStatus(
            @PathVariable Long awbId,
            @RequestParam AwbStatus status) {
        AirWaybillDto awb = cargoService.updateAwbStatus(awbId, status);
        return ResponseEntity.ok(ApiResponse.ok("Air Waybill status updated", awb));
    }
}
