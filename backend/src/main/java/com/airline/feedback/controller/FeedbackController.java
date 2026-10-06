package com.airline.feedback.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.feedback.dto.AviationNpsSummaryDto;
import com.airline.feedback.dto.CustomerReviewDto;
import com.airline.feedback.dto.FlightRatingSummaryDto;
import com.airline.feedback.dto.SubmitReviewRequest;
import com.airline.feedback.service.FeedbackService;
import com.airline.security.user.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@Tag(name = "Customer Feedback & Net Promoter Score", description = "Endpoints for post-flight traveler satisfaction ratings, reviews, and NPS metrics")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    @Operation(summary = "Submit a post-flight passenger review and Net Promoter Score (0-10)")
    public ResponseEntity<ApiResponse<CustomerReviewDto>> submitReview(
            @Valid @RequestBody SubmitReviewRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long userId = principal != null ? principal.getId() : null;
        CustomerReviewDto review = feedbackService.submitReview(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Review submitted successfully", review));
    }

    @GetMapping("/flight/{flightId}")
    @Operation(summary = "Get all customer reviews for a specific flight")
    public ResponseEntity<ApiResponse<List<CustomerReviewDto>>> getReviewsByFlight(
            @PathVariable Long flightId) {
        List<CustomerReviewDto> list = feedbackService.getReviewsByFlight(flightId);
        return ResponseEntity.ok(ApiResponse.ok(list));
    }

    @GetMapping("/flight/{flightId}/summary")
    @Operation(summary = "Get aggregated sub-category rating scores (Cleanliness, Crew, Punctuality, Food) for a flight")
    public ResponseEntity<ApiResponse<FlightRatingSummaryDto>> getFlightRatingSummary(
            @PathVariable Long flightId) {
        FlightRatingSummaryDto summary = feedbackService.getFlightRatingSummary(flightId);
        return ResponseEntity.ok(ApiResponse.ok(summary));
    }

    @GetMapping("/nps")
    @Operation(summary = "Get airline-wide Net Promoter Score (NPS) breakdown across Promoters, Passives, and Detractors")
    public ResponseEntity<ApiResponse<AviationNpsSummaryDto>> getAirlineNpsSummary() {
        AviationNpsSummaryDto nps = feedbackService.getAirlineNpsSummary();
        return ResponseEntity.ok(ApiResponse.ok(nps));
    }
}
