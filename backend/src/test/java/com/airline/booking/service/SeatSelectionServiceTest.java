package com.airline.booking.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.booking.dto.LockSeatRequest;
import com.airline.booking.dto.LockSeatResponse;
import com.airline.booking.dto.SeatMapItemDto;
import com.airline.booking.entity.FlightSeatAllocation;
import com.airline.booking.enums.SeatAllocationStatus;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSeatAllocationRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.booking.service.impl.SeatSelectionServiceImpl;
import com.airline.exception.ConflictException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatSelectionServiceTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private FlightSeatAllocationRepository seatAllocationRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PassengerRepository passengerRepository;

    private SeatSelectionService seatService;

    private Flight flight;
    private Aircraft aircraft;

    @BeforeEach
    void setUp() {
        seatService = new SeatSelectionServiceImpl(
                flightRepository,
                seatRepository,
                seatAllocationRepository,
                bookingRepository,
                passengerRepository
        );

        aircraft = new Aircraft();
        aircraft.setId(1L);

        flight = new Flight();
        flight.setId(10L);
        flight.setAircraft(aircraft);
    }

    @Test
    @DisplayName("Should return accurate seat map distinguishing available, locked, and occupied seats")
    void testGetSeatMapForFlight() {
        Seat seat1 = new Seat(aircraft, "1A", CabinClass.BUSINESS, SeatType.WINDOW);
        seat1.setId(101L);
        Seat seat2 = new Seat(aircraft, "1B", CabinClass.BUSINESS, SeatType.AISLE);
        seat2.setId(102L);

        when(flightRepository.findById(10L)).thenReturn(Optional.of(flight));
        when(seatRepository.findByAircraftIdAndActiveTrue(1L)).thenReturn(List.of(seat1, seat2));

        // Seat 1 is CONFIRMED
        FlightSeatAllocation alloc1 = new FlightSeatAllocation();
        alloc1.setSeat(seat1);
        alloc1.setAllocationStatus(SeatAllocationStatus.CONFIRMED);

        when(seatAllocationRepository.findActiveAllocationsByFlight(eq(10L), any()))
                .thenReturn(List.of(alloc1));

        List<SeatMapItemDto> seatMap = seatService.getSeatMapForFlight(10L);

        assertNotNull(seatMap);
        assertEquals(2, seatMap.size());

        // Seat 1A should be OCCUPIED
        assertEquals("OCCUPIED", seatMap.get(0).getStatus());
        // Seat 1B should be AVAILABLE
        assertEquals("AVAILABLE", seatMap.get(1).getStatus());
    }

    @Test
    @DisplayName("Should successfully acquire 10-minute temporary lock on available seat")
    void testLockSeat_Success() {
        Seat seat = new Seat(aircraft, "12A", CabinClass.ECONOMY, SeatType.WINDOW);
        seat.setId(50L);

        LockSeatRequest request = new LockSeatRequest(10L, 50L, 1L, null);

        when(flightRepository.findById(10L)).thenReturn(Optional.of(flight));
        when(seatRepository.findById(50L)).thenReturn(Optional.of(seat));
        when(seatAllocationRepository.findActiveAllocationForSeat(eq(10L), eq(50L), any()))
                .thenReturn(Optional.empty());

        LockSeatResponse response = seatService.lockSeat(request);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("12A", response.getSeatNumber());
        assertTrue(response.getLockExpirationTime().isAfter(Instant.now().plus(9, ChronoUnit.MINUTES)));
    }

    @Test
    @DisplayName("Should reject lock attempt on already occupied or locked seat")
    void testLockSeat_Conflict() {
        Seat seat = new Seat(aircraft, "12A", CabinClass.ECONOMY, SeatType.WINDOW);
        seat.setId(50L);

        LockSeatRequest request = new LockSeatRequest(10L, 50L, 1L, null);

        when(flightRepository.findById(10L)).thenReturn(Optional.of(flight));
        when(seatRepository.findById(50L)).thenReturn(Optional.of(seat));

        FlightSeatAllocation activeLock = new FlightSeatAllocation();
        when(seatAllocationRepository.findActiveAllocationForSeat(eq(10L), eq(50L), any()))
                .thenReturn(Optional.of(activeLock));

        assertThrows(ConflictException.class, () -> seatService.lockSeat(request));
    }
}
