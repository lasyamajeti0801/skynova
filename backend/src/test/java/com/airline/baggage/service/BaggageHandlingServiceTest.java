package com.airline.baggage.service;

import com.airline.audit.service.AuditService;
import com.airline.baggage.dto.BaggageItemDto;
import com.airline.baggage.dto.BaggageTrackingDto;
import com.airline.baggage.dto.RegisterBaggageRequest;
import com.airline.baggage.dto.ScanBaggageRequest;
import com.airline.baggage.entity.BaggageItem;
import com.airline.baggage.entity.BaggageTrackingScan;
import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.enums.CargoCompartment;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.baggage.repository.BaggageTrackingScanRepository;
import com.airline.baggage.service.impl.BaggageHandlingServiceImpl;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.booking.repository.PassengerRepository;
import com.airline.checkin.repository.CheckInRecordRepository;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BaggageHandlingServiceTest {

    @Mock
    private BaggageItemRepository baggageRepository;
    @Mock
    private BaggageTrackingScanRepository trackingScanRepository;
    @Mock
    private PassengerRepository passengerRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private CheckInRecordRepository checkInRecordRepository;
    @Mock
    private AuditService auditService;

    private BaggageHandlingService baggageService;

    private Passenger passenger;
    private Flight flight;
    private BaggageItem baggageItem;

    @BeforeEach
    void setUp() {
        baggageService = new BaggageHandlingServiceImpl(
                baggageRepository,
                trackingScanRepository,
                passengerRepository,
                flightRepository,
                checkInRecordRepository,
                auditService
        );

        Booking booking = new Booking();
        booking.setPnr("SF9900");

        passenger = new Passenger();
        passenger.setId(10L);
        passenger.setFirstName("Alice");
        passenger.setLastName("Cooper");
        passenger.setBooking(booking);

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF303");

        baggageItem = new BaggageItem(
                "0001234567", passenger, flight, null,
                new BigDecimal("21.50"), CargoCompartment.FORWARD_HOLD,
                "E28011602000002100000001", "CAROUSEL-2"
        );
        baggageItem.setId(500L);
    }

    @Test
    @DisplayName("Should successfully register checked baggage item and generate 10-digit IATA tag")
    void testRegisterBaggage_Success() {
        when(passengerRepository.findById(10L)).thenReturn(Optional.of(passenger));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(baggageRepository.save(any(BaggageItem.class))).thenAnswer(inv -> {
            BaggageItem b = inv.getArgument(0);
            b.setId(500L);
            return b;
        });

        RegisterBaggageRequest request = new RegisterBaggageRequest(
                10L, 100L, null, new BigDecimal("21.50"), CargoCompartment.FORWARD_HOLD, "CAROUSEL-2");

        BaggageItemDto result = baggageService.registerBaggage(request);

        assertNotNull(result);
        assertEquals(10, result.getTagNumber().length());
        assertTrue(result.getTagNumber().startsWith("000"));
        assertNotNull(result.getRfidEpc());
        assertEquals(BaggageStatus.CHECKED_IN, result.getStatus());
        verify(trackingScanRepository).save(any(BaggageTrackingScan.class));
    }

    @Test
    @DisplayName("Should update baggage status and append tracking scan log")
    void testScanBaggage_Success() {
        when(baggageRepository.findByTagNumber("0001234567")).thenReturn(Optional.of(baggageItem));
        when(baggageRepository.save(any(BaggageItem.class))).thenAnswer(inv -> inv.getArgument(0));

        ScanBaggageRequest request = new ScanBaggageRequest(
                "0001234567", BaggageStatus.SECURITY_SCREENED, "Matrix X-Ray Belt 4", "screener_9", "Cleared", null);

        BaggageItemDto result = baggageService.scanBaggage(request);

        assertNotNull(result);
        assertEquals(BaggageStatus.SECURITY_SCREENED, result.getStatus());
        assertEquals("Matrix X-Ray Belt 4", result.getLastScannedLocation());
        verify(trackingScanRepository).save(any(BaggageTrackingScan.class));
    }

    @Test
    @DisplayName("Should track baggage milestone progress and retrieve full scan history")
    void testTrackBaggageByTag() {
        when(baggageRepository.findByTagNumber("0001234567")).thenReturn(Optional.of(baggageItem));

        BaggageTrackingScan s1 = new BaggageTrackingScan(
                baggageItem, BaggageStatus.CHECKED_IN, "Desk 1", "agent", "Checked in");
        s1.setId(1L);

        when(trackingScanRepository.findByBaggageIdOrderByScannedAtDesc(500L)).thenReturn(List.of(s1));

        BaggageTrackingDto tracking = baggageService.trackBaggageByTag("0001234567");

        assertNotNull(tracking);
        assertEquals(0, tracking.getCurrentStageIndex()); // Stage 0 = CHECKED_IN
        assertEquals(1, tracking.getScanHistory().size());
        assertEquals("Desk 1", tracking.getScanHistory().get(0).getScannedLocation());
    }
}
