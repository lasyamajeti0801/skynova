package com.airline.loyalty.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.loyalty.dto.AccrueFlightMilesRequest;
import com.airline.loyalty.dto.AwardRedemptionDto;
import com.airline.loyalty.dto.LoyaltyAccountDto;
import com.airline.loyalty.dto.MileageTransactionDto;
import com.airline.loyalty.dto.RedeemAwardRequest;
import com.airline.loyalty.dto.TransferPointsRequest;
import com.airline.loyalty.service.LoyaltyService;
import com.airline.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty")
@Tag(name = "Frequent Flyer & Loyalty Rewards", description = "Endpoints for traveler tier status, mileage accruals, award redemptions, and family pooling")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    public LoyaltyController(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current passenger's loyalty account profile and elite tier benefits")
    public ResponseEntity<ApiResponse<LoyaltyAccountDto>> getMyLoyaltyAccount(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long userId) {
        Long targetId = principal != null ? principal.getId() : userId;
        LoyaltyAccountDto account = loyaltyService.getOrCreateAccount(targetId != null ? targetId : 1L);
        return ResponseEntity.ok(ApiResponse.ok(account));
    }

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Look up a loyalty account by SkyHigh Rewards account number")
    public ResponseEntity<ApiResponse<LoyaltyAccountDto>> getAccountByNumber(
            @PathVariable String accountNumber) {
        LoyaltyAccountDto account = loyaltyService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(ApiResponse.ok(account));
    }

    @PostMapping("/accrue")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Accrue mileage points and tier qualifying sectors for a flight sector")
    public ResponseEntity<ApiResponse<LoyaltyAccountDto>> accrueMiles(
            @Valid @RequestBody AccrueFlightMilesRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long userId) {
        Long targetId = principal != null ? principal.getId() : userId;
        LoyaltyAccountDto account = loyaltyService.accrueMiles(targetId != null ? targetId : 1L, request);
        return ResponseEntity.ok(ApiResponse.ok("Miles accrued successfully", account));
    }

    @PostMapping("/redeem")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Redeem loyalty points for award flights, cabin upgrades, lounge passes, or extra baggage")
    public ResponseEntity<ApiResponse<AwardRedemptionDto>> redeemAward(
            @Valid @RequestBody RedeemAwardRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long userId) {
        Long targetId = principal != null ? principal.getId() : userId;
        AwardRedemptionDto redemption = loyaltyService.redeemAward(targetId != null ? targetId : 1L, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Award redeemed successfully", redemption));
    }

    @PostMapping("/transfer")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Transfer loyalty points to another traveler or family member account")
    public ResponseEntity<ApiResponse<Void>> transferPoints(
            @Valid @RequestBody TransferPointsRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long userId) {
        Long targetId = principal != null ? principal.getId() : userId;
        loyaltyService.transferPoints(targetId != null ? targetId : 1L, request);
        return ResponseEntity.ok(ApiResponse.ok("Points transferred successfully", null));
    }

    @GetMapping("/transactions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get transaction ledger history for mileage earned, bonuses, transfers, and redemptions")
    public ResponseEntity<ApiResponse<List<MileageTransactionDto>>> getTransactions(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long userId) {
        Long targetId = principal != null ? principal.getId() : userId;
        List<MileageTransactionDto> list = loyaltyService.getAccountTransactions(targetId != null ? targetId : 1L);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/redemptions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get list of active and redeemed award vouchers")
    public ResponseEntity<ApiResponse<List<AwardRedemptionDto>>> getRedemptions(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long userId) {
        Long targetId = principal != null ? principal.getId() : userId;
        List<AwardRedemptionDto> list = loyaltyService.getAccountRedemptions(targetId != null ? targetId : 1L);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }
}
