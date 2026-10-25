package com.airline.charter.service;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.charter.dto.CharterQuoteDto;
import com.airline.charter.dto.RequestCharterQuoteRequest;
import com.airline.charter.entity.CharterAircraft;
import com.airline.charter.entity.CharterQuote;
import com.airline.charter.enums.CharterQuoteStatus;
import com.airline.charter.repository.CharterAircraftRepository;
import com.airline.charter.repository.CharterQuoteRepository;
import com.airline.charter.service.impl.CharterFlightServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CharterFlightServiceTest {

    @Mock
    private CharterAircraftRepository aircraftRepository;
    @Mock
    private CharterQuoteRepository quoteRepository;
    @Mock
    private AirportRepository airportRepository;
    @Mock
    private AuditService auditService;

    private CharterFlightService charterService;

    private CharterAircraft aircraft;
    private Airport departure;
    private Airport arrival;
    private CharterQuote quote;

    @BeforeEach
    void setUp() {
        charterService = new CharterFlightServiceImpl(
                aircraftRepository,
                quoteRepository,
                airportRepository,
                auditService
        );

        departure = new Airport();
        departure.setId(1L);
        departure.setIataCode("JFK");

        arrival = new Airport();
        arrival.setId(2L);
        arrival.setIataCode("LHR");

        aircraft = new CharterAircraft(
                "N900GA", "Gulfstream G650ER", 14,
                new BigDecimal("10000.00"), 7500, departure, true);
        aircraft.setId(10L);

        quote = new CharterQuote(
                "CHQ-TEST001", "Acme VIP", "vip@acme.com",
                aircraft, departure, arrival, LocalDate.now(),
                new BigDecimal("5.0"), new BigDecimal("50000.00"),
                new BigDecimal("2800.00"), new BigDecimal("1500.00"),
                new BigDecimal("54300.00"), CharterQuoteStatus.PROPOSED);
        quote.setId(100L);
    }

    @Test
    @DisplayName("Should calculate flight cost and generate unique charter quote")
    void testCreateQuote() {
        when(aircraftRepository.findById(10L)).thenReturn(Optional.of(aircraft));
        when(airportRepository.findById(1L)).thenReturn(Optional.of(departure));
        when(airportRepository.findById(2L)).thenReturn(Optional.of(arrival));
        when(quoteRepository.save(any(CharterQuote.class))).thenAnswer(inv -> {
            CharterQuote q = inv.getArgument(0);
            q.setId(200L);
            return q;
        });

        RequestCharterQuoteRequest request = new RequestCharterQuoteRequest(
                "Acme Corp", "executive@acme.com", 10L, 1L, 2L,
                LocalDate.now(), new BigDecimal("3.0"));

        CharterQuoteDto result = charterService.createQuote(request);

        assertNotNull(result);
        assertTrue(result.getQuoteNumber().startsWith("CHQ-"));
        assertEquals(new BigDecimal("30000.00"), result.getBaseCharterCost());
        // 30000 + 2800 + 1500 = 34300.00
        assertEquals(new BigDecimal("34300.00"), result.getTotalCharterPrice());
        verify(quoteRepository).save(any(CharterQuote.class));
    }

    @Test
    @DisplayName("Should accept charter quote and transition status")
    void testAcceptQuote() {
        when(quoteRepository.findByQuoteNumber("CHQ-TEST001")).thenReturn(Optional.of(quote));
        when(quoteRepository.save(any(CharterQuote.class))).thenReturn(quote);

        CharterQuoteDto result = charterService.acceptQuote("CHQ-TEST001");

        assertNotNull(result);
        assertEquals(CharterQuoteStatus.ACCEPTED, result.getQuoteStatus());
        verify(quoteRepository).save(any(CharterQuote.class));
    }
}
