package com.airline.ancillary.controller;

import com.airline.ancillary.dto.AddAncillaryOrderRequest;
import com.airline.ancillary.dto.AncillaryItemDto;
import com.airline.ancillary.dto.BookingAncillaryOrderDto;
import com.airline.ancillary.dto.CarbonOffsetContributionDto;
import com.airline.ancillary.dto.InflightMealOptionDto;
import com.airline.ancillary.dto.WifiAccessPassDto;
import com.airline.ancillary.enums.AncillaryCategory;
import com.airline.ancillary.service.AncillaryService;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/ancillary")
@Tag(name = "Ancillary Services & In-Flight Dining", description = "Endpoints for in-flight Wi-Fi, pre-order meals, seat upgrades, VIP airport escorts, and carbon offsets")
public class AncillaryController {

    private final AncillaryService ancillaryService;

    public AncillaryController(AncillaryService ancillaryService) {
        this.ancillaryService = ancillaryService;
    }

    @GetMapping("/catalog")
    @Operation(summary = "Get full active catalog of ancillary products and services")
    public ResponseEntity<ApiResponse<List<AncillaryItemDto>>> getCatalog() {
        List<AncillaryItemDto> items = ancillaryService.getCatalog();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }

    @GetMapping("/catalog/category/{category}")
    @Operation(summary = "Get ancillary catalog items filtered by specific category")
    public ResponseEntity<ApiResponse<List<AncillaryItemDto>>> getCatalogByCategory(
            @PathVariable AncillaryCategory category) {
        List<AncillaryItemDto> items = ancillaryService.getCatalogByCategory(category);
        return ResponseEntity.ok(ApiResponse.ok(items));
    }

    @GetMapping("/meals")
    @Operation(summary = "Get available pre-order gourmet dining options with dietary and allergen details")
    public ResponseEntity<ApiResponse<List<InflightMealOptionDto>>> getInflightMeals() {
        List<InflightMealOptionDto> meals = ancillaryService.getInflightMeals();
        return ResponseEntity.ok(ApiResponse.ok(meals));
    }

    @PostMapping("/order")
    @Operation(summary = "Add ancillary product or meal to a booking reservation")
    public ResponseEntity<ApiResponse<BookingAncillaryOrderDto>> addAncillaryOrder(
            @Valid @RequestBody AddAncillaryOrderRequest request) {
        BookingAncillaryOrderDto order = ancillaryService.addAncillaryOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Ancillary service added to booking", order));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Get all ancillary orders associated with a booking reservation")
    public ResponseEntity<ApiResponse<List<BookingAncillaryOrderDto>>> getOrdersByBooking(
            @PathVariable Long bookingId) {
        List<BookingAncillaryOrderDto> orders = ancillaryService.getOrdersByBooking(bookingId);
        return ResponseEntity.ok(ApiResponse.ok(orders));
    }

    @PostMapping("/wifi/issue")
    @Operation(summary = "Issue a satellite high-speed in-flight Wi-Fi voucher pass for a flight sector")
    public ResponseEntity<ApiResponse<WifiAccessPassDto>> issueWifiPass(
            @RequestParam Long bookingId,
            @RequestParam Long flightId,
            @RequestParam(defaultValue = "Full Flight Satellite Wi-Fi") String planName) {
        WifiAccessPassDto pass = ancillaryService.issueWifiPass(bookingId, flightId, planName);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Wi-Fi pass issued successfully", pass));
    }

    @PostMapping("/carbon-offset")
    @Operation(summary = "Contribute to flight carbon offset and Sustainable Aviation Fuel (SAF) fund")
    public ResponseEntity<ApiResponse<CarbonOffsetContributionDto>> contributeCarbonOffset(
            @RequestParam Long bookingId,
            @RequestParam Long flightId,
            @RequestParam BigDecimal co2Kg) {
        CarbonOffsetContributionDto cert = ancillaryService.contributeCarbonOffset(bookingId, flightId, co2Kg);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Carbon offset certificate generated", cert));
    }
}
