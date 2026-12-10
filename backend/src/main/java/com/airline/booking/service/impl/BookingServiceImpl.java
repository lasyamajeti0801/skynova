package com.airline.booking.service.impl;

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
import com.airline.booking.enums.SeatAllocationStatus;
import com.airline.booking.repository.BookingFlightRepository;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSeatAllocationRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.booking.service.BookingService;
import com.airline.common.dto.PageResponse;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.dto.FlightDto;
import com.airline.flight.entity.Flight;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.repository.FlightRepository;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    private static final String PNR_CHARACTERS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int PNR_LENGTH = 6;
    private static final Duration SEAT_LOCK_DURATION = Duration.ofMinutes(10);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final BookingFlightRepository bookingFlightRepository;
    private final FlightSeatAllocationRepository seatAllocationRepository;
    private final FlightRepository flightRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            PassengerRepository passengerRepository,
            BookingFlightRepository bookingFlightRepository,
            FlightSeatAllocationRepository seatAllocationRepository,
            FlightRepository flightRepository,
            SeatRepository seatRepository,
            UserRepository userRepository,
            AuditService auditService) {
        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
        this.bookingFlightRepository = bookingFlightRepository;
        this.seatAllocationRepository = seatAllocationRepository;
        this.flightRepository = flightRepository;
        this.seatRepository = seatRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public BookingDto createBooking(CreateBookingRequest request, Long userId) {
        User user = null;
        if (userId != null) {
            user = userRepository.findById(userId).orElse(null);
        }

        // 1. Validate flight legs
        List<Flight> flights = new ArrayList<>();
        BigDecimal totalFare = BigDecimal.ZERO;

        for (Long flightId : request.getFlightIds()) {
            Flight flight = flightRepository.findById(flightId)
                    .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

            if (flight.getStatus() != FlightStatus.SCHEDULED && flight.getStatus() != FlightStatus.BOARDING) {
                throw new BusinessRuleException("Flight " + flight.getFlightNumber() + " is not open for booking (Status: " + flight.getStatus() + ")");
            }

            // Check seat inventory
            int requiredSeats = request.getPassengers().size();
            int availableSeats = switch (request.getCabinClass()) {
                case ECONOMY, PREMIUM_ECONOMY -> flight.getEconomySeatsAvailable();
                case BUSINESS -> flight.getBusinessSeatsAvailable();
                case FIRST -> flight.getFirstClassSeatsAvailable();
            };

            if (availableSeats < requiredSeats) {
                throw new ConflictException("Insufficient seats available in " + request.getCabinClass() +
                        " on flight " + flight.getFlightNumber() + " (Available: " + availableSeats + ", Requested: " + requiredSeats + ")");
            }

            flights.add(flight);

            // Multiplier for cabin class
            BigDecimal classMultiplier = switch (request.getCabinClass()) {
                case ECONOMY -> BigDecimal.ONE;
                case PREMIUM_ECONOMY -> new BigDecimal("1.40");
                case BUSINESS -> new BigDecimal("2.50");
                case FIRST -> new BigDecimal("4.00");
            };

            BigDecimal flightFare = flight.getBaseFare().multiply(classMultiplier)
                    .multiply(BigDecimal.valueOf(request.getPassengers().size()));
            totalFare = totalFare.add(flightFare);
        }

        // 2. Generate unique PNR
        String pnr = generateUniquePnr();
        String bookingRef = UUID.randomUUID().toString();

        Booking booking = new Booking(
                pnr,
                user,
                request.getContactEmail().trim().toLowerCase(),
                request.getContactPhone().trim(),
                totalFare,
                "USD",
                bookingRef
        );

        Booking savedBooking = bookingRepository.save(booking);

        // 3. Persist Passengers
        List<Passenger> savedPassengers = new ArrayList<>();
        for (PassengerDto pDto : request.getPassengers()) {
            Passenger p = new Passenger(
                    savedBooking,
                    pDto.getTitle(),
                    pDto.getFirstName().trim(),
                    pDto.getLastName().trim(),
                    pDto.getDateOfBirth(),
                    pDto.getGender(),
                    pDto.getPassportNumber() != null ? pDto.getPassportNumber().trim() : null,
                    pDto.getPassportExpiry(),
                    pDto.getNationality(),
                    pDto.getPassengerType()
            );
            savedPassengers.add(passengerRepository.save(p));
        }

        // 4. Associate Booking Flights
        int seq = 1;
        for (Flight flight : flights) {
            BookingFlight bf = new BookingFlight(savedBooking, flight, seq++, request.getCabinClass());
            bookingFlightRepository.save(bf);
        }

        // 5. Lock Selected Seats (if passengers selected seats during booking)
        Instant lockExpiry = Instant.now().plus(SEAT_LOCK_DURATION);
        for (int i = 0; i < request.getPassengers().size(); i++) {
            PassengerDto pDto = request.getPassengers().get(i);
            Passenger savedP = savedPassengers.get(i);

            if (pDto.getSelectedSeatId() != null) {
                Long seatId = pDto.getSelectedSeatId();
                Flight firstLeg = flights.get(0);

                Seat seat = seatRepository.findById(seatId)
                        .orElseThrow(() -> new ResourceNotFoundException("Seat", "id", seatId));

                // Check active lock or confirmation on this seat
                Optional<FlightSeatAllocation> activeAlloc = seatAllocationRepository.findActiveAllocationForSeat(
                        firstLeg.getId(), seat.getId(), Instant.now());

                if (activeAlloc.isPresent()) {
                    throw new ConflictException("Seat " + seat.getSeatNumber() + " on flight " + firstLeg.getFlightNumber() +
                            " is currently locked or occupied by another passenger");
                }

                BigDecimal surcharge = (seat.getSeatType() == SeatType.EMERGENCY_EXIT)
                        ? new BigDecimal("25.00") : BigDecimal.ZERO;

                FlightSeatAllocation allocation = new FlightSeatAllocation(
                        firstLeg, seat, savedP, savedBooking, lockExpiry, surcharge);
                seatAllocationRepository.save(allocation);

                // Add surcharge to total amount
                if (surcharge.compareTo(BigDecimal.ZERO) > 0) {
                    savedBooking.setTotalAmount(savedBooking.getTotalAmount().add(surcharge));
                }
            }
        }

        bookingRepository.save(savedBooking);

        auditService.logAction(
                "CREATE_BOOKING",
                "Booking",
                savedBooking.getId().toString(),
                null,
                "Initiated booking PNR " + savedBooking.getPnr() + " for " + savedBooking.getContactEmail(),
                null,
                null
        );

        return toBookingDto(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDetailDto getBookingByPnr(String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", pnr));
        return toDetailDto(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookingDto> getUserBookings(Long userId, Pageable pageable) {
        Page<BookingDto> page = bookingRepository.findByUserId(userId, pageable).map(this::toBookingDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public BookingDto confirmBooking(String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", pnr));

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            return toBookingDto(booking);
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);

        // Update seat allocations to CONFIRMED
        List<FlightSeatAllocation> allocations = seatAllocationRepository.findByBookingId(booking.getId());
        for (FlightSeatAllocation alloc : allocations) {
            alloc.setAllocationStatus(SeatAllocationStatus.CONFIRMED);
            seatAllocationRepository.save(alloc);
        }

        // Decrement available seat inventories on each flight leg
        List<BookingFlight> bookingFlights = bookingFlightRepository.findByBookingId(booking.getId());
        int passengerCount = booking.getPassengers().size();

        for (BookingFlight bf : bookingFlights) {
            Flight flight = bf.getFlight();
            CabinClass cabin = bf.getCabinClass();

            switch (cabin) {
                case ECONOMY, PREMIUM_ECONOMY ->
                        flight.setEconomySeatsAvailable(Math.max(0, flight.getEconomySeatsAvailable() - passengerCount));
                case BUSINESS ->
                        flight.setBusinessSeatsAvailable(Math.max(0, flight.getBusinessSeatsAvailable() - passengerCount));
                case FIRST ->
                        flight.setFirstClassSeatsAvailable(Math.max(0, flight.getFirstClassSeatsAvailable() - passengerCount));
            }
            flightRepository.save(flight);
        }

        Booking saved = bookingRepository.save(booking);

        auditService.logAction(
                "CONFIRM_BOOKING",
                "Booking",
                saved.getId().toString(),
                BookingStatus.INITIATED.name(),
                BookingStatus.CONFIRMED.name(),
                null,
                null
        );

        return toBookingDto(saved);
    }

    @Override
    @Transactional
    public BookingDto cancelBooking(String pnr, String reason) {
        Booking booking = bookingRepository.findByPnr(pnr.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", pnr));

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BusinessRuleException("Booking " + pnr + " is already cancelled");
        }

        boolean wasConfirmed = (booking.getBookingStatus() == BookingStatus.CONFIRMED);
        booking.setBookingStatus(BookingStatus.CANCELLED);

        // Release seat allocations
        List<FlightSeatAllocation> allocations = seatAllocationRepository.findByBookingId(booking.getId());
        for (FlightSeatAllocation alloc : allocations) {
            alloc.setAllocationStatus(SeatAllocationStatus.RELEASED);
            seatAllocationRepository.save(alloc);
        }

        // Restore seat inventory on flights if booking was confirmed
        if (wasConfirmed) {
            List<BookingFlight> bookingFlights = bookingFlightRepository.findByBookingId(booking.getId());
            int passengerCount = booking.getPassengers().size();

            for (BookingFlight bf : bookingFlights) {
                Flight flight = bf.getFlight();
                CabinClass cabin = bf.getCabinClass();

                switch (cabin) {
                    case ECONOMY, PREMIUM_ECONOMY ->
                            flight.setEconomySeatsAvailable(flight.getEconomySeatsAvailable() + passengerCount);
                    case BUSINESS ->
                            flight.setBusinessSeatsAvailable(flight.getBusinessSeatsAvailable() + passengerCount);
                    case FIRST ->
                            flight.setFirstClassSeatsAvailable(flight.getFirstClassSeatsAvailable() + passengerCount);
                }
                flightRepository.save(flight);
            }
        }

        Booking saved = bookingRepository.save(booking);

        auditService.logAction(
                "CANCEL_BOOKING",
                "Booking",
                saved.getId().toString(),
                null,
                "Cancelled booking PNR " + saved.getPnr() + " (Reason: " + reason + ")",
                null,
                null
        );

        return toBookingDto(saved);
    }

    private String generateUniquePnr() {
        for (int attempt = 0; attempt < 15; attempt++) {
            StringBuilder sb = new StringBuilder(PNR_LENGTH);
            for (int i = 0; i < PNR_LENGTH; i++) {
                sb.append(PNR_CHARACTERS.charAt(RANDOM.nextInt(PNR_CHARACTERS.length())));
            }
            String pnr = sb.toString();
            if (!bookingRepository.existsByPnr(pnr)) {
                return pnr;
            }
        }
        // Fallback with timestamp hash
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private BookingDto toBookingDto(Booking b) {
        List<String> flightNumbers = bookingFlightRepository.findByBookingId(b.getId()).stream()
                .map(bf -> bf.getFlight().getFlightNumber())
                .toList();

        int passengerCount = b.getPassengers() != null ? b.getPassengers().size() : 0;

        return new BookingDto(
                b.getId(),
                b.getPnr(),
                b.getContactEmail(),
                b.getContactPhone(),
                b.getBookingStatus(),
                b.getTotalAmount(),
                b.getCurrency(),
                b.getBookingReference(),
                passengerCount,
                flightNumbers,
                b.getCreatedAt()
        );
    }

    private BookingDetailDto toDetailDto(Booking b) {
        List<PassengerDto> pDtos = passengerRepository.findByBookingId(b.getId()).stream()
                .map(p -> {
                    PassengerDto dto = new PassengerDto(
                            p.getTitle(),
                            p.getFirstName(),
                            p.getLastName(),
                            p.getDateOfBirth(),
                            p.getGender(),
                            p.getPassportNumber(),
                            p.getPassportExpiry(),
                            p.getNationality(),
                            p.getPassengerType(),
                            null
                    );
                    dto.setId(p.getId());

                    // Find seat allocation
                    seatAllocationRepository.findByBookingId(b.getId()).stream()
                            .filter(a -> a.getPassenger().getId().equals(p.getId()))
                            .findFirst()
                            .ifPresent(a -> {
                                dto.setSelectedSeatId(a.getSeat().getId());
                                dto.setSelectedSeatNumber(a.getSeat().getSeatNumber());
                            });

                    return dto;
                })
                .toList();

        List<FlightDto> flightDtos = bookingFlightRepository.findByBookingId(b.getId()).stream()
                .map(bf -> {
                    Flight f = bf.getFlight();
                    FlightDto fDto = new FlightDto();
                    fDto.setId(f.getId());
                    fDto.setFlightNumber(f.getFlightNumber());
                    fDto.setAirlineName(f.getAirline().getName());
                    fDto.setAirlineIata(f.getAirline().getIataCode());
                    fDto.setOriginIata(f.getRoute().getOriginAirport().getIataCode());
                    fDto.setOriginCity(f.getRoute().getOriginAirport().getCity());
                    fDto.setDestinationIata(f.getRoute().getDestinationAirport().getIataCode());
                    fDto.setDestinationCity(f.getRoute().getDestinationAirport().getCity());
                    fDto.setScheduledDepartureTime(f.getScheduledDepartureTime());
                    fDto.setScheduledArrivalTime(f.getScheduledArrivalTime());
                    fDto.setStatus(f.getStatus());
                    fDto.setBaseFare(f.getBaseFare());
                    return fDto;
                })
                .toList();

        return new BookingDetailDto(
                b.getId(),
                b.getPnr(),
                b.getContactEmail(),
                b.getContactPhone(),
                b.getBookingStatus(),
                b.getTotalAmount(),
                b.getCurrency(),
                b.getBookingReference(),
                pDtos,
                flightDtos,
                b.getCreatedAt()
        );
    }
}
