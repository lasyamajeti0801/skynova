package com.airline.feedback.service;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.feedback.dto.AviationNpsSummaryDto;
import com.airline.feedback.dto.CustomerReviewDto;
import com.airline.feedback.dto.SubmitReviewRequest;
import com.airline.feedback.entity.CustomerReview;
import com.airline.feedback.repository.CustomerReviewRepository;
import com.airline.feedback.service.impl.FeedbackServiceImpl;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private CustomerReviewRepository reviewRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditService auditService;

    private FeedbackService feedbackService;

    private Booking booking;
    private Flight flight;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackServiceImpl(
                reviewRepository,
                bookingRepository,
                flightRepository,
                userRepository,
                auditService
        );

        booking = new Booking();
        booking.setId(10L);
        booking.setPnr("SF1234");

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF101");
    }

    @Test
    @DisplayName("Should successfully submit post-flight passenger review and NPS rating")
    void testSubmitReview_Success() {
        when(reviewRepository.existsByBookingIdAndFlightId(10L, 100L)).thenReturn(false);
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));

        when(reviewRepository.save(any(CustomerReview.class))).thenAnswer(inv -> {
            CustomerReview r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        SubmitReviewRequest request = new SubmitReviewRequest(
                10L, 100L, "John Smith", 5, 5, 5, 4, 5, 10,
                "Superb flight", "Comfortable seats and pleasant crew");

        CustomerReviewDto result = feedbackService.submitReview(request, null);

        assertNotNull(result);
        assertEquals(5, result.getOverallRating());
        assertEquals(10, result.getNpsScore());
        assertEquals("SF1234", result.getPnr());
        verify(reviewRepository).save(any(CustomerReview.class));
    }

    @Test
    @DisplayName("Should accurately compute airline-wide Net Promoter Score (NPS)")
    void testGetAirlineNpsSummary() {
        // 70 Promoters (9-10), 20 Passives (7-8), 10 Detractors (0-6) = 100 total
        // NPS = 70% - 10% = +60.00
        when(reviewRepository.countPromoters()).thenReturn(70L);
        when(reviewRepository.countPassives()).thenReturn(20L);
        when(reviewRepository.countDetractors()).thenReturn(10L);

        AviationNpsSummaryDto nps = feedbackService.getAirlineNpsSummary();

        assertNotNull(nps);
        assertEquals(100L, nps.getTotalResponses());
        assertEquals(new BigDecimal("70.00"), nps.getPromoterPercentage());
        assertEquals(new BigDecimal("10.00"), nps.getDetractorPercentage());
        assertEquals(new BigDecimal("60.00"), nps.getNetPromoterScore());
    }
}
