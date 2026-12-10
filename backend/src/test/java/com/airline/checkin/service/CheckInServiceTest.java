package com.airline.checkin.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.airline.entity.Airline;
import com.airline.airport.entity.Airport;
import com.airline.airport.entity.Gate;
import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.FlightSeatAllocation;
import com.airline.booking.entity.Passenger;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.enums.PassengerType;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSeatAllocationRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.checkin.dto.CheckInRequest;
import com.airline.checkin.dto.CheckInResponseDto;
import com.airline.checkin.entity.BoardingPass;
import com.airline.checkin.entity.CheckInRecord;
import com.airline.checkin.repository.BoardingPassRepository;
import com.airline.checkin.repository.CheckInRecordRepository;
import com.airline.checkin.service.impl.CheckInServiceImpl;
import com.airline.exception.BusinessRuleException;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.Route;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckInServiceTest {

    @Mock
    private CheckInRecordRepository checkInRepository;
    @Mock
    private BoardingPassRepository boardingPassRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private PassengerRepository passengerRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private FlightSeatAllocationRepository seatAllocationRepository;
    @Mock
    private AuditService auditService;

    private CheckInService checkInService;

    private Booking booking;
    private Flight flight;
    private Passenger passenger;
    private Seat seat;

    @BeforeEach
    void setUp() {
        checkInService = new CheckInServiceImpl(
                checkInRepository,
                boardingPassRepository,
                bookingRepository,
                flightRepository,
                passengerRepository,
                seatRepository,
                seatAllocationRepository,
                auditService
        );

        booking = new Booking();
        booking.setId(1L);
        booking.setPnr("SF7788");
        booking.setBookingReference("ref-uuid-1234");
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        passenger = new Passenger();
        passenger.setId(10L);
        passenger.setFirstName("Robert");
        passenger.setLastName("Smith");
        passenger.setBooking(booking);
        passenger.setPassengerType(PassengerType.ADULT);

        Airline airline = new Airline("SkyFlow", "SF", "SKF", "SKYFLOW", "US", null);
        Airport origin = new Airport();
        origin.setIataCode("JFK");
        Airport dest = new Airport();
        dest.setIataCode("LHR");
        Route route = new Route(airline, origin, dest, 5500, 420);

        Gate gate = new Gate();
        gate.setGateNumber("B22");

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF101");
        flight.setAirline(airline);
        flight.setRoute(route);
        flight.setDepartureGate(gate);
        flight.setStatus(FlightStatus.SCHEDULED);
        // Departure in 12 hours (within 24h window)
        flight.setScheduledDepartureTime(Instant.now().plus(12, ChronoUnit.HOURS));

        seat = new Seat(new Aircraft(), "14A", CabinClass.ECONOMY, SeatType.WINDOW);
        seat.setId(50L);
    }

    @Test
    @DisplayName("Should successfully check in passenger and generate boarding pass with sequence number")
    void testCheckInPassenger_Success() {
        CheckInRequest request = new CheckInRequest(
                "SF7788", 100L, 10L, 50L, 1, new BigDecimal("20.00"));

        when(bookingRepository.findByPnr("SF7788")).thenReturn(Optional.of(booking));
        when(passengerRepository.findById(10L)).thenReturn(Optional.of(passenger));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(checkInRepository.findByFlightIdAndPassengerId(100L, 10L)).thenReturn(Optional.empty());
        when(seatRepository.findById(50L)).thenReturn(Optional.of(seat));
        when(checkInRepository.findMaxSequenceNumberByFlightId(100L)).thenReturn(0);

        when(checkInRepository.save(any(CheckInRecord.class))).thenAnswer(inv -> {
            CheckInRecord r = inv.getArgument(0);
            r.setId(500L);
            return r;
        });

        when(boardingPassRepository.save(any(BoardingPass.class))).thenAnswer(inv -> {
            BoardingPass bp = inv.getArgument(0);
            bp.setId(600L);
            return bp;
        });

        CheckInResponseDto response = checkInService.checkInPassenger(request);

        assertNotNull(response);
        assertEquals("SF7788", response.getPnr());
        assertEquals("Robert Smith", response.getPassengerName());
        assertEquals("SF101", response.getFlightNumber());
        assertEquals("14A", response.getSeatNumber());
        assertEquals(1, response.getSequenceNumber());
        assertEquals("GROUP 3", response.getBoardingGroup());
        assertEquals("B22", response.getGateNumber());
    }

    @Test
    @DisplayName("Should reject check-in when flight departure is > 24 hours away")
    void testCheckInPassenger_TooEarlyWindow() {
        flight.setScheduledDepartureTime(Instant.now().plus(36, ChronoUnit.HOURS)); // > 24h

        CheckInRequest request = new CheckInRequest("SF7788", 100L, 10L, 50L, 0, BigDecimal.ZERO);

        when(bookingRepository.findByPnr("SF7788")).thenReturn(Optional.of(booking));
        when(passengerRepository.findById(10L)).thenReturn(Optional.of(passenger));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));

        assertThrows(BusinessRuleException.class, () -> checkInService.checkInPassenger(request));
    }

    @Test
    @DisplayName("Should reject check-in when booking is not confirmed")
    void testCheckInPassenger_UnconfirmedBooking() {
        booking.setBookingStatus(BookingStatus.INITIATED);

        CheckInRequest request = new CheckInRequest("SF7788", 100L, 10L, 50L, 0, BigDecimal.ZERO);

        when(bookingRepository.findByPnr("SF7788")).thenReturn(Optional.of(booking));

        assertThrows(BusinessRuleException.class, () -> checkInService.checkInPassenger(request));
    }
}
