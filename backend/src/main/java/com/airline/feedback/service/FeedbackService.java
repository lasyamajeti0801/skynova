package com.airline.feedback.service;

import com.airline.feedback.dto.AviationNpsSummaryDto;
import com.airline.feedback.dto.CustomerReviewDto;
import com.airline.feedback.dto.FlightRatingSummaryDto;
import com.airline.feedback.dto.SubmitReviewRequest;

import java.util.List;

public interface FeedbackService {

    CustomerReviewDto submitReview(SubmitReviewRequest request, Long userId);

    List<CustomerReviewDto> getReviewsByFlight(Long flightId);

    FlightRatingSummaryDto getFlightRatingSummary(Long flightId);

    AviationNpsSummaryDto getAirlineNpsSummary();
}
