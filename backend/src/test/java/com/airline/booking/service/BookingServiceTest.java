package com.airline.booking.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.audit.service.AuditService;
import com.airline.booking.dto.BookingDetailDto;
import com.airline.booking.dto.BookingDto;
import com.airline.booking.dto.CreateBookingRequest;
import com.airline.booking.dto.PassengerDto;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.BookingFlight;
import com.airline.booking.entity.FlightSeatAllocation;
import com.airline.booking.entity.Passenger;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.enums.PassengerType;
import com.airline.booking.enums.SeatAllocationStatus;
import com.airline.booking.repository.BookingFlightRepository;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSeatAllocationRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.booking.service.impl.BookingServiceImpl;
import com.airline.exception.ConflictException;
import com.airline.flight.entity.Flight;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.repository.FlightRepository;
import com.airline.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PassengerRepository passengerRepository;
    @Mock
    private BookingFlightRepository bookingFlightRepository;
    @Mock
    private FlightSeatAllocationRepository seatAllocationRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditService auditService;

    private BookingService bookingService;

    private Flight testFlight;

    @BeforeEach
    void setUp() {
        bookingService = new BookingServiceImpl(
                bookingRepository,
                passengerRepository,
                bookingFlightRepository,
                seatAllocationRepository,
                flightRepository,
                seatRepository,
                userRepository,
                auditService
        );

        testFlight = new Flight();
        testFlight.setId(10L);
        testFlight.setFlightNumber("SF101");
        testFlight.setStatus(FlightStatus.SCHEDULED);
        testFlight.setBaseFare(new BigDecimal("500.00"));
        testFlight.setEconomySeatsAvailable(150);
        testFlight.setBusinessSeatsAvailable(30);
        testFlight.setFirstClassSeatsAvailable(10);
    }

    @Test
    @DisplayName("Should successfully initiate a new booking and generate a 6-character PNR")
    void testCreateBooking_Success() {
        PassengerDto p1 = new PassengerDto(
                "MR", "John", "Doe", LocalDate.of(1985, 4, 12),
                "MALE", "P12345678", LocalDate.of(2030, 1, 1), "US", PassengerType.ADULT, null
        );

        CreateBookingRequest request = new CreateBookingRequest(
                List.of(10L), CabinClass.ECONOMY, "john.doe@test.com", "+1 555-0100", List.of(p1)
        );

        when(flightRepository.findById(10L)).thenReturn(Optional.of(testFlight));
        when(bookingRepository.existsByPnr(any())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(100L);
            return b;
        });
        when(passengerRepository.save(any(Passenger.class))).thenAnswer(inv -> {
            Passenger p = inv.getArgument(0);
            p.setId(200L);
            return p;
        });

        BookingDto result = bookingService.createBooking(request, null);

        assertNotNull(result);
        assertEquals(6, result.getPnr().length());
        assertEquals("john.doe@test.com", result.getContactEmail());
        assertEquals(new BigDecimal("500.00"), result.getTotalAmount());
        assertEquals(BookingStatus.INITIATED, result.getBookingStatus());
    }

    @Test
    @DisplayName("Should reject booking if selected seat is already locked by another passenger")
    void testCreateBooking_SeatLockConflict() {
        PassengerDto p1 = new PassengerDto(
                "MR", "Jane", "Doe", LocalDate.of(1992, 8, 20),
                "FEMALE", "P98765432", null, "US", PassengerType.ADULT, 50L
        );

        CreateBookingRequest request = new CreateBookingRequest(
                List.of(10L), CabinClass.ECONOMY, "jane@test.com", "+1 555-0101", List.of(p1)
        );

        Seat seat = new Seat(new Aircraft(), "12A", CabinClass.ECONOMY, SeatType.WINDOW);
        seat.setId(50L);

        when(flightRepository.findById(10L)).thenReturn(Optional.of(testFlight));
        when(bookingRepository.existsByPnr(any())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(101L);
            return b;
        });
        when(passengerRepository.save(any(Passenger.class))).thenAnswer(inv -> inv.getArgument(0));
        when(seatRepository.findById(50L)).thenReturn(Optional.of(seat));

        // Simulate active lock on seat 50
        FlightSeatAllocation activeAlloc = new FlightSeatAllocation();
        when(seatAllocationRepository.findActiveAllocationForSeat(eq(10L), eq(50L), any()))
                .thenReturn(Optional.of(activeAlloc));

        assertThrows(ConflictException.class, () -> bookingService.createBooking(request, null));
    }

    @Test
    @DisplayName("Should confirm booking and decrement flight seat inventory")
    void testConfirmBooking_Success() {
        Booking booking = new Booking();
        booking.setId(100L);
        booking.setPnr("SF7788");
        booking.setBookingStatus(BookingStatus.INITIATED);

        Passenger p = new Passenger();
        p.setId(1L);
        booking.setPassengers(List.of(p));

        BookingFlight bf = new BookingFlight(booking, testFlight, 1, CabinClass.ECONOMY);

        when(bookingRepository.findByPnr("SF7788")).thenReturn(Optional.of(booking));
        when(seatAllocationRepository.findByBookingId(100L)).thenReturn(Collections.emptyList());
        when(bookingFlightRepository.findByBookingId(100L)).thenReturn(List.of(bf));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingDto result = bookingService.confirmBooking("SF7788");

        assertNotNull(result);
        assertEquals(BookingStatus.CONFIRMED, result.getBookingStatus());
        assertEquals(149, testFlight.getEconomySeatsAvailable()); // 150 - 1 = 149
    }

    @Test
    @DisplayName("Should cancel confirmed booking and restore flight seat inventory")
    void testCancelBooking_RestoresSeats() {
        Booking booking = new Booking();
        booking.setId(200L);
        booking.setPnr("SF9900");
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        Passenger p = new Passenger();
        p.setId(1L);
        booking.setPassengers(List.of(p));

        testFlight.setEconomySeatsAvailable(149);
        BookingFlight bf = new BookingFlight(booking, testFlight, 1, CabinClass.ECONOMY);

        when(bookingRepository.findByPnr("SF9900")).thenReturn(Optional.of(booking));
        when(seatAllocationRepository.findByBookingId(200L)).thenReturn(Collections.emptyList());
        when(bookingFlightRepository.findByBookingId(200L)).thenReturn(List.of(bf));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingDto result = bookingService.cancelBooking("SF9900", "Customer request");

        assertNotNull(result);
        assertEquals(BookingStatus.CANCELLED, result.getBookingStatus());
        assertEquals(150, testFlight.getEconomySeatsAvailable()); // Restored to 150
    }
}
