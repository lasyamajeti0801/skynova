package com.airline.baggage.service;

import com.airline.airline.entity.Airline;
import com.airline.airport.entity.Airport;
import com.airline.audit.service.AuditService;
import com.airline.baggage.dto.FilePirClaimRequest;
import com.airline.baggage.dto.LostLuggageClaimDto;
import com.airline.baggage.dto.UpdatePirStatusRequest;
import com.airline.baggage.entity.BaggageItem;
import com.airline.baggage.entity.LostLuggageClaim;
import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.enums.PirClaimStatus;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.baggage.repository.LostLuggageClaimRepository;
import com.airline.baggage.service.impl.LostLuggageServiceImpl;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.Route;
import com.airline.flight.repository.FlightRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LostLuggageServiceTest {

    @Mock
    private LostLuggageClaimRepository claimRepository;
    @Mock
    private BaggageItemRepository baggageRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PassengerRepository passengerRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private LostLuggageService lostLuggageService;

    private Booking booking;
    private Passenger passenger;
    private Flight flight;
    private BaggageItem baggageItem;

    @BeforeEach
    void setUp() {
        lostLuggageService = new LostLuggageServiceImpl(
                claimRepository,
                baggageRepository,
                bookingRepository,
                passengerRepository,
                flightRepository,
                auditService
        );

        booking = new Booking();
        booking.setId(1L);
        booking.setPnr("SF4455");

        passenger = new Passenger();
        passenger.setId(10L);
        passenger.setFirstName("David");
        passenger.setLastName("Miller");

        Airline airline = new Airline();
        airline.setIataCode("SF");

        Airport dest = new Airport();
        dest.setIataCode("LHR");

        Route route = new Route();
        route.setDestinationAirport(dest);

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF101");
        flight.setAirline(airline);
        flight.setRoute(route);

        baggageItem = new BaggageItem();
        baggageItem.setTagNumber("0009988776");
        baggageItem.setStatus(BaggageStatus.CHECKED_IN);
    }

    @Test
    @DisplayName("Should file Property Irregularity Report (PIR) and mark baggage status as LOST")
    void testFileClaim_Success() {
        when(bookingRepository.findByPnr("SF4455")).thenReturn(Optional.of(booking));
        when(passengerRepository.findById(10L)).thenReturn(Optional.of(passenger));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(baggageRepository.findByTagNumber("0009988776")).thenReturn(Optional.of(baggageItem));

        when(claimRepository.save(any(LostLuggageClaim.class))).thenAnswer(inv -> {
            LostLuggageClaim c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        FilePirClaimRequest request = new FilePirClaimRequest(
                "SF4455", 10L, 100L, "0009988776", "Black Samsonite spinner hardcase",
                "Hotel Strand, London", "+447123456789");

        LostLuggageClaimDto result = lostLuggageService.fileClaim(request);

        assertNotNull(result);
        assertTrue(result.getPirReference().startsWith("LHR-SF-"));
        assertEquals(PirClaimStatus.FILED, result.getClaimStatus());
        assertEquals(BaggageStatus.LOST, baggageItem.getStatus());
        verify(baggageRepository).save(baggageItem);
    }

    @Test
    @DisplayName("Should update PIR claim status to RESOLVED and deliver bag")
    void testUpdateClaimStatus_Resolved() {
        LostLuggageClaim claim = new LostLuggageClaim(
                "LHR-SF-00101", baggageItem, booking, passenger, flight,
                "Black Samsonite", "Address", "Phone");
        claim.setId(5L);

        when(claimRepository.findByPirReference("LHR-SF-00101")).thenReturn(Optional.of(claim));
        when(claimRepository.save(any(LostLuggageClaim.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdatePirStatusRequest request = new UpdatePirStatusRequest(
                PirClaimStatus.RESOLVED, BigDecimal.ZERO, "Bag found and returned to hotel");

        LostLuggageClaimDto result = lostLuggageService.updateClaimStatus("LHR-SF-00101", request);

        assertNotNull(result);
        assertEquals(PirClaimStatus.RESOLVED, result.getClaimStatus());
        assertNotNull(result.getResolvedAt());
        assertEquals(BaggageStatus.CAROUSEL_DELIVERED, baggageItem.getStatus());
    }
}
