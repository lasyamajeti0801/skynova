package com.airline.analytics.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.enums.AircraftStatus;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.analytics.dto.ExecutiveKpiSummaryDto;
import com.airline.analytics.service.impl.AnalyticsServiceImpl;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.baggage.repository.LostLuggageClaimRepository;
import com.airline.booking.entity.Booking;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.repository.BookingRepository;
import com.airline.feedback.dto.AviationNpsSummaryDto;
import com.airline.feedback.service.FeedbackService;
import com.airline.flight.entity.Flight;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.repository.FlightRepository;
import com.airline.flight.repository.RouteRepository;
import com.airline.payment.repository.RefundRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private RouteRepository routeRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RefundRepository refundRepository;
    @Mock
    private AircraftRepository aircraftRepository;
    @Mock
    private BaggageItemRepository baggageItemRepository;
    @Mock
    private LostLuggageClaimRepository lostLuggageClaimRepository;
    @Mock
    private FeedbackService feedbackService;

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsServiceImpl(
                flightRepository,
                routeRepository,
                bookingRepository,
                refundRepository,
                aircraftRepository,
                baggageItemRepository,
                lostLuggageClaimRepository,
                feedbackService
        );
    }

    @Test
    @DisplayName("Should accurately compute executive aviation operational KPIs")
    void testGetExecutiveKpiSummary() {
        // Mock flights: 1 on-time completed flight
        Flight f1 = new Flight();
        f1.setStatus(FlightStatus.COMPLETED);
        f1.setScheduledDepartureTime(Instant.parse("2026-09-01T10:00:00Z"));
        f1.setActualDepartureTime(Instant.parse("2026-09-01T10:05:00Z")); // 5 min delay <= 15 min OTP

        when(flightRepository.findAll()).thenReturn(List.of(f1));

        // Mock bookings: $1500 revenue
        Booking b1 = new Booking();
        b1.setBookingStatus(BookingStatus.CONFIRMED);
        b1.setTotalAmount(new BigDecimal("1500.00"));
        when(bookingRepository.findAll()).thenReturn(List.of(b1));

        // Mock refunds: none
        when(refundRepository.findAll()).thenReturn(Collections.emptyList());

        // Mock fleet: 2 aircraft, 2 available = 100%
        Aircraft a1 = new Aircraft();
        a1.setStatus(AircraftStatus.AVAILABLE);
        Aircraft a2 = new Aircraft();
        a2.setStatus(AircraftStatus.AVAILABLE);
        when(aircraftRepository.findAll()).thenReturn(List.of(a1, a2));

        // Mock baggage: 100 bags, 1 claim = 10.00 MBR
        when(baggageItemRepository.count()).thenReturn(100L);
        when(lostLuggageClaimRepository.count()).thenReturn(1L);

        // Mock NPS: +70.00
        AviationNpsSummaryDto npsDto = new AviationNpsSummaryDto(
                50, 40, 5, 5, new BigDecimal("80.00"), new BigDecimal("10.00"), new BigDecimal("70.00"));
        when(feedbackService.getAirlineNpsSummary()).thenReturn(npsDto);

        ExecutiveKpiSummaryDto summary = analyticsService.getExecutiveKpiSummary();

        assertNotNull(summary);
        assertEquals(1, summary.getTotalFlights());
        assertEquals(1, summary.getCompletedFlights());
        assertEquals(new BigDecimal("100.00"), summary.getOnTimePerformancePercentage());
        assertEquals(new BigDecimal("1500.00"), summary.getTotalRevenue());
        assertEquals(new BigDecimal("1500.00"), summary.getNetRevenue());
        assertEquals(new BigDecimal("100.00"), summary.getFleetAvailabilityPercentage());
        assertEquals(new BigDecimal("10.00"), summary.getBaggageMishandlingRate());
        assertEquals(new BigDecimal("70.00"), summary.getNetPromoterScore());
    }
}
