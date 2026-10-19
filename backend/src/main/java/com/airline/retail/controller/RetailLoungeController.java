package com.airline.retail.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.retail.dto.AirportLoungeDto;
import com.airline.retail.dto.ConcessionStoreDto;
import com.airline.retail.dto.CreateDutyFreeOrderRequest;
import com.airline.retail.dto.DutyFreeOrderDto;
import com.airline.retail.dto.DutyFreeProductDto;
import com.airline.retail.dto.LoungeAccessPassDto;
import com.airline.retail.dto.PurchaseLoungePassRequest;
import com.airline.retail.enums.ProductCategory;
import com.airline.retail.service.RetailLoungeService;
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
@RequestMapping("/api/retail")
@Tag(name = "Airport Retail & VIP Lounges", description = "Endpoints for terminal concession directory, Duty-Free pre-orders, and VIP lounge access passes")
public class RetailLoungeController {

    private final RetailLoungeService retailService;

    public RetailLoungeController(RetailLoungeService retailService) {
        this.retailService = retailService;
    }

    @GetMapping("/stores/{airportId}")
    @Operation(summary = "Get directory of terminal concession stores, cafes and boutiques")
    public ResponseEntity<ApiResponse<List<ConcessionStoreDto>>> getStores(
            @PathVariable Long airportId) {
        List<ConcessionStoreDto> stores = retailService.getStoresByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(stores));
    }

    @GetMapping("/duty-free/catalog")
    @Operation(summary = "Get active Duty-Free product catalog with tax-free savings")
    public ResponseEntity<ApiResponse<List<DutyFreeProductDto>>> getDutyFreeCatalog() {
        List<DutyFreeProductDto> catalog = retailService.getDutyFreeCatalog();
        return ResponseEntity.ok(ApiResponse.ok(catalog));
    }

    @GetMapping("/duty-free/catalog/category/{category}")
    @Operation(summary = "Get Duty-Free catalog filtered by product category")
    public ResponseEntity<ApiResponse<List<DutyFreeProductDto>>> getDutyFreeByCategory(
            @PathVariable ProductCategory category) {
        List<DutyFreeProductDto> catalog = retailService.getDutyFreeCatalogByCategory(category);
        return ResponseEntity.ok(ApiResponse.ok(catalog));
    }

    @PostMapping("/duty-free/order")
    @Operation(summary = "Pre-order Duty-Free items for direct gate delivery or seat delivery")
    public ResponseEntity<ApiResponse<DutyFreeOrderDto>> createDutyFreeOrder(
            @Valid @RequestBody CreateDutyFreeOrderRequest request) {
        DutyFreeOrderDto order = retailService.createDutyFreeOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Duty-free order placed successfully", order));
    }

    @GetMapping("/duty-free/orders/booking/{bookingId}")
    @Operation(summary = "Get all duty-free pre-orders associated with a booking reservation")
    public ResponseEntity<ApiResponse<List<DutyFreeOrderDto>>> getOrdersByBooking(
            @PathVariable Long bookingId) {
        List<DutyFreeOrderDto> orders = retailService.getOrdersByBooking(bookingId);
        return ResponseEntity.ok(ApiResponse.ok(orders));
    }

    @GetMapping("/lounges/{airportId}")
    @Operation(summary = "Get luxury VIP airport lounges and amenities directory")
    public ResponseEntity<ApiResponse<List<AirportLoungeDto>>> getLounges(
            @PathVariable Long airportId) {
        List<AirportLoungeDto> lounges = retailService.getLoungesByAirport(airportId);
        return ResponseEntity.ok(ApiResponse.ok(lounges));
    }

    @PostMapping("/lounges/pass")
    @Operation(summary = "Purchase a VIP lounge day pass for departure or layover transit")
    public ResponseEntity<ApiResponse<LoungeAccessPassDto>> purchaseLoungePass(
            @Valid @RequestBody PurchaseLoungePassRequest request) {
        LoungeAccessPassDto pass = retailService.purchaseLoungePass(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Lounge pass generated successfully", pass));
    }

    @PostMapping("/lounges/checkin")
    @Operation(summary = "Check in to VIP lounge reception using lounge pass code")
    public ResponseEntity<ApiResponse<LoungeAccessPassDto>> checkInToLounge(
            @RequestParam String passNumber) {
        LoungeAccessPassDto pass = retailService.checkInToLounge(passNumber);
        return ResponseEntity.ok(ApiResponse.ok("Welcome to the lounge! Check-in confirmed.", pass));
    }
}
