package com.airline.booking.service.impl;

import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.SeatType;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.booking.dto.LockSeatRequest;
import com.airline.booking.dto.LockSeatResponse;
import com.airline.booking.dto.SeatMapItemDto;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.FlightSeatAllocation;
import com.airline.booking.entity.Passenger;
import com.airline.booking.enums.SeatAllocationStatus;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSeatAllocationRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.booking.service.SeatSelectionService;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SeatSelectionServiceImpl implements SeatSelectionService {

    private static final Duration SEAT_LOCK_DURATION = Duration.ofMinutes(10);

    private final FlightRepository flightRepository;
    private final SeatRepository seatRepository;
    private final FlightSeatAllocationRepository seatAllocationRepository;
    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;

    public SeatSelectionServiceImpl(
            FlightRepository flightRepository,
            SeatRepository seatRepository,
            FlightSeatAllocationRepository seatAllocationRepository,
            BookingRepository bookingRepository,
            PassengerRepository passengerRepository) {
        this.flightRepository = flightRepository;
        this.seatRepository = seatRepository;
        this.seatAllocationRepository = seatAllocationRepository;
        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatMapItemDto> getSeatMapForFlight(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        List<Seat> seats = seatRepository.findByAircraftIdAndActiveTrue(flight.getAircraft().getId());
        List<FlightSeatAllocation> activeAllocations = seatAllocationRepository.findActiveAllocationsByFlight(
                flightId, Instant.now());

        Map<Long, FlightSeatAllocation> allocationMap = activeAllocations.stream()
                .collect(Collectors.toMap(a -> a.getSeat().getId(), a -> a, (a1, a2) -> a1));

        List<SeatMapItemDto> result = new ArrayList<>();
        for (Seat seat : seats) {
            String status = "AVAILABLE";
            FlightSeatAllocation alloc = allocationMap.get(seat.getId());

            if (alloc != null) {
                if (alloc.getAllocationStatus() == SeatAllocationStatus.CONFIRMED) {
                    status = "OCCUPIED";
                } else if (alloc.isLockActive()) {
                    status = "LOCKED";
                }
            }

            BigDecimal surcharge = (seat.getSeatType() == SeatType.EMERGENCY_EXIT)
                    ? new BigDecimal("25.00") : BigDecimal.ZERO;

            result.add(new SeatMapItemDto(
                    seat.getId(),
                    seat.getSeatNumber(),
                    seat.getCabinClass(),
                    seat.getSeatType(),
                    status,
                    surcharge
            ));
        }

        return result;
    }

    @Override
    @Transactional
    public LockSeatResponse lockSeat(LockSeatRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));
        Seat seat = seatRepository.findById(request.getSeatId())
                .orElseThrow(() -> new ResourceNotFoundException("Seat", "id", request.getSeatId()));

        // Check if already active
        Optional<FlightSeatAllocation> existingAlloc = seatAllocationRepository.findActiveAllocationForSeat(
                flight.getId(), seat.getId(), Instant.now());

        if (existingAlloc.isPresent()) {
            throw new ConflictException("Seat " + seat.getSeatNumber() + " is already occupied or locked by another passenger");
        }

        Booking booking = null;
        if (request.getBookingId() != null) {
            booking = bookingRepository.findById(request.getBookingId()).orElse(null);
        }

        Passenger passenger = null;
        if (request.getPassengerId() != null) {
            passenger = passengerRepository.findById(request.getPassengerId()).orElse(null);
        }

        Instant expiry = Instant.now().plus(SEAT_LOCK_DURATION);
        BigDecimal surcharge = (seat.getSeatType() == SeatType.EMERGENCY_EXIT)
                ? new BigDecimal("25.00") : BigDecimal.ZERO;

        // Clean up any stale/expired allocation on this exact (flight, seat) before inserting
        seatAllocationRepository.findByFlightIdAndSeatId(flight.getId(), seat.getId()).ifPresent(seatAllocationRepository::delete);

        FlightSeatAllocation allocation = new FlightSeatAllocation(
                flight, seat, passenger, booking, expiry, surcharge);
        seatAllocationRepository.save(allocation);

        return new LockSeatResponse(
                true,
                seat.getId(),
                seat.getSeatNumber(),
                expiry,
                surcharge,
                "Seat " + seat.getSeatNumber() + " locked successfully for 10 minutes"
        );
    }

    @Override
    @Transactional
    public void releaseSeatLock(Long flightId, Long seatId) {
        seatAllocationRepository.findByFlightIdAndSeatId(flightId, seatId).ifPresent(alloc -> {
            if (alloc.getAllocationStatus() == SeatAllocationStatus.LOCKED) {
                seatAllocationRepository.delete(alloc);
            }
        });
    }
}
