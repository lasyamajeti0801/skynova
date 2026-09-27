package com.airline.checkin.service.impl;

import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.FlightSeatAllocation;
import com.airline.booking.entity.Passenger;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.FlightSeatAllocationRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.checkin.dto.BoardingPassDto;
import com.airline.checkin.dto.CheckInRequest;
import com.airline.checkin.dto.CheckInResponseDto;
import com.airline.checkin.entity.BoardingPass;
import com.airline.checkin.entity.CheckInRecord;
import com.airline.checkin.enums.CheckInStatus;
import com.airline.checkin.repository.BoardingPassRepository;
import com.airline.checkin.repository.CheckInRecordRepository;
import com.airline.checkin.service.CheckInService;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CheckInServiceImpl implements CheckInService {

    private static final Duration MAX_CHECKIN_LEAD_TIME = Duration.ofHours(24);
    private static final Duration MIN_CHECKIN_LEAD_TIME = Duration.ofMinutes(45);

    private final CheckInRecordRepository checkInRepository;
    private final BoardingPassRepository boardingPassRepository;
    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final PassengerRepository passengerRepository;
    private final SeatRepository seatRepository;
    private final FlightSeatAllocationRepository seatAllocationRepository;
    private final AuditService auditService;

    public CheckInServiceImpl(
            CheckInRecordRepository checkInRepository,
            BoardingPassRepository boardingPassRepository,
            BookingRepository bookingRepository,
            FlightRepository flightRepository,
            PassengerRepository passengerRepository,
            SeatRepository seatRepository,
            FlightSeatAllocationRepository seatAllocationRepository,
            AuditService auditService) {
        this.checkInRepository = checkInRepository;
        this.boardingPassRepository = boardingPassRepository;
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.passengerRepository = passengerRepository;
        this.seatRepository = seatRepository;
        this.seatAllocationRepository = seatAllocationRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public CheckInResponseDto checkInPassenger(CheckInRequest request) {
        // 1. Validate Booking
        Booking booking = bookingRepository.findByPnr(request.getPnr().toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", request.getPnr()));

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("Only confirmed ticket reservations are eligible for check-in");
        }

        // 2. Validate Passenger
        Passenger passenger = passengerRepository.findById(request.getPassengerId())
                .orElseThrow(() -> new ResourceNotFoundException("Passenger", "id", request.getPassengerId()));

        if (!passenger.getBooking().getId().equals(booking.getId())) {
            throw new BusinessRuleException("Passenger does not belong to booking PNR " + booking.getPnr());
        }

        // 3. Validate Flight
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        if (flight.getStatus() != FlightStatus.SCHEDULED && flight.getStatus() != FlightStatus.BOARDING) {
            throw new BusinessRuleException("Flight " + flight.getFlightNumber() + " is currently in " +
                    flight.getStatus() + " status and is closed for check-in");
        }

        // 4. Validate Check-in Window (Between 24 hours and 45 minutes before departure)
        Instant now = Instant.now();
        Instant depTime = flight.getScheduledDepartureTime();

        if (now.isBefore(depTime.minus(MAX_CHECKIN_LEAD_TIME))) {
            throw new BusinessRuleException("Check-in opens 24 hours prior to scheduled departure");
        }

        if (now.isAfter(depTime.minus(MIN_CHECKIN_LEAD_TIME))) {
            throw new BusinessRuleException("Check-in has closed for this flight (45 minutes prior to departure)");
        }

        // 5. Check if already checked in
        Optional<CheckInRecord> existing = checkInRepository.findByFlightIdAndPassengerId(flight.getId(), passenger.getId());
        if (existing.isPresent()) {
            CheckInRecord cir = existing.get();
            BoardingPass bp = boardingPassRepository.findByCheckInRecordId(cir.getId())
                    .orElseThrow(() -> new IllegalStateException("Boarding pass missing for check-in record"));
            return toResponseDto(cir, bp, flight);
        }

        // 6. Resolve Seat
        Seat seat;
        if (request.getSeatId() != null) {
            seat = seatRepository.findById(request.getSeatId())
                    .orElseThrow(() -> new ResourceNotFoundException("Seat", "id", request.getSeatId()));
        } else {
            // Check if passenger has pre-allocated seat
            Optional<FlightSeatAllocation> allocOpt = seatAllocationRepository.findByBookingId(booking.getId()).stream()
                    .filter(a -> a.getPassenger().getId().equals(passenger.getId()) && a.getFlight().getId().equals(flight.getId()))
                    .findFirst();

            if (allocOpt.isPresent()) {
                seat = allocOpt.get().getSeat();
            } else {
                throw new BusinessRuleException("Seat selection is required to issue boarding pass");
            }
        }

        // 7. Monotonic Check-in Sequence Number per flight
        int nextSeq = checkInRepository.findMaxSequenceNumberByFlightId(flight.getId()) + 1;

        // 8. Boarding Group determination
        String boardingGroup = determineBoardingGroup(seat);

        // 9. Generate IATA BCBP Standard Barcode Payload
        String barcode = generateIataBarcodePayload(passenger, booking.getPnr(), flight, seat, nextSeq);

        // 10. Persist Check-In Record
        CheckInRecord checkIn = new CheckInRecord(
                booking,
                flight,
                passenger,
                seat,
                nextSeq,
                flight.getDepartureGate(),
                barcode,
                request.getBaggageCount(),
                request.getBaggageWeightKg()
        );
        CheckInRecord savedCheckIn = checkInRepository.save(checkIn);

        // 11. Generate Boarding Pass
        String bpNumber = "BP-" + flight.getFlightNumber() + "-" + String.format("%04d", nextSeq);
        String eticketNumber = "001-" + String.format("%010d", Math.abs(booking.getBookingReference().hashCode()));
        Instant boardingTime = depTime.minus(40, ChronoUnit.MINUTES);
        Instant gateClosingTime = depTime.minus(15, ChronoUnit.MINUTES);

        BoardingPass boardingPass = new BoardingPass(
                savedCheckIn,
                bpNumber,
                barcode,
                eticketNumber,
                boardingTime,
                gateClosingTime,
                boardingGroup
        );
        BoardingPass savedBp = boardingPassRepository.save(boardingPass);

        auditService.logAction(
                "PASSENGER_CHECKIN",
                "CheckInRecord",
                savedCheckIn.getId().toString(),
                null,
                "Checked in " + passenger.getFullName() + " for " + flight.getFlightNumber() +
                        " (Seat " + seat.getSeatNumber() + ", Seq " + nextSeq + ")",
                null,
                null
        );

        return toResponseDto(savedCheckIn, savedBp, flight);
    }

    @Override
    @Transactional(readOnly = true)
    public BoardingPassDto getBoardingPassByPnr(String pnr, Long passengerId) {
        Booking booking = bookingRepository.findByPnr(pnr.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", pnr));

        List<CheckInRecord> records = checkInRepository.findByBookingId(booking.getId());
        CheckInRecord record = records.stream()
                .filter(r -> r.getPassenger().getId().equals(passengerId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CheckInRecord", "passengerId", passengerId));

        BoardingPass bp = boardingPassRepository.findByCheckInRecordId(record.getId())
                .orElseThrow(() -> new ResourceNotFoundException("BoardingPass", "checkInRecordId", record.getId()));

        return toBoardingPassDto(record, bp);
    }

    @Override
    @Transactional(readOnly = true)
    public BoardingPassDto getBoardingPassByNumber(String boardingPassNumber) {
        BoardingPass bp = boardingPassRepository.findByBoardingPassNumber(boardingPassNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("BoardingPass", "boardingPassNumber", boardingPassNumber));
        return toBoardingPassDto(bp.getCheckInRecord(), bp);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BoardingPassDto> getBoardingPassesForBooking(String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", pnr));

        List<CheckInRecord> records = checkInRepository.findByBookingId(booking.getId());
        List<BoardingPassDto> result = new ArrayList<>();

        for (CheckInRecord r : records) {
            boardingPassRepository.findByCheckInRecordId(r.getId())
                    .ifPresent(bp -> result.add(toBoardingPassDto(r, bp)));
        }

        return result;
    }

    private String determineBoardingGroup(Seat seat) {
        if (seat.getCabinClass() == CabinClass.FIRST) {
            return "GROUP 1";
        } else if (seat.getCabinClass() == CabinClass.BUSINESS) {
            return "GROUP 2";
        }

        // Parse row number
        String seatNum = seat.getSeatNumber();
        int row = 30;
        try {
            row = Integer.parseInt(seatNum.replaceAll("\\D+", ""));
        } catch (Exception ignored) {
        }

        return (row <= 15) ? "GROUP 3" : "GROUP 4";
    }

    private String generateIataBarcodePayload(Passenger p, String pnr, Flight f, Seat s, int seq) {
        String cleanName = (p.getLastName().toUpperCase() + "/" + p.getFirstName().toUpperCase());
        if (cleanName.length() > 20) {
            cleanName = cleanName.substring(0, 20);
        } else {
            cleanName = String.format("%-20s", cleanName);
        }

        int dayOfYear = f.getScheduledDepartureTime().atZone(ZoneOffset.UTC).getDayOfYear();
        char cabinCode = switch (s.getCabinClass()) {
            case FIRST -> 'F';
            case BUSINESS -> 'C';
            case PREMIUM_ECONOMY -> 'W';
            case ECONOMY -> 'Y';
        };

        return "M1" + cleanName + "E" + pnr + " " +
                f.getRoute().getOriginAirport().getIataCode() +
                f.getRoute().getDestinationAirport().getIataCode() +
                f.getAirline().getIataCode() + " " +
                String.format("%04d", Integer.parseInt(f.getFlightNumber().replaceAll("\\D+", ""))) + " " +
                String.format("%03d", dayOfYear) + cabinCode +
                String.format("%-4s", s.getSeatNumber()) +
                String.format("%04d", seq) + " 147";
    }

    private CheckInResponseDto toResponseDto(CheckInRecord cir, BoardingPass bp, Flight flight) {
        String gate = cir.getGate() != null ? cir.getGate().getGateNumber() :
                (flight.getDepartureGate() != null ? flight.getDepartureGate().getGateNumber() : "TBD");

        return new CheckInResponseDto(
                cir.getId(),
                cir.getBooking().getPnr(),
                cir.getPassenger().getFullName(),
                flight.getFlightNumber(),
                flight.getRoute().getOriginAirport().getIataCode(),
                flight.getRoute().getDestinationAirport().getIataCode(),
                cir.getSeat().getSeatNumber(),
                cir.getSequenceNumber(),
                bp.getId(),
                bp.getBoardingPassNumber(),
                cir.getBarcodePayload(),
                bp.getBoardingTime(),
                bp.getGateClosingTime(),
                gate,
                bp.getBoardingGroup()
        );
    }

    private BoardingPassDto toBoardingPassDto(CheckInRecord r, BoardingPass bp) {
        Flight f = r.getFlight();
        String gate = r.getGate() != null ? r.getGate().getGateNumber() :
                (f.getDepartureGate() != null ? f.getDepartureGate().getGateNumber() : "TBD");

        return new BoardingPassDto(
                bp.getId(),
                bp.getBoardingPassNumber(),
                r.getBooking().getPnr(),
                r.getPassenger().getFullName(),
                f.getFlightNumber(),
                f.getAirline().getName(),
                f.getAirline().getIataCode(),
                f.getRoute().getOriginAirport().getIataCode(),
                f.getRoute().getOriginAirport().getCity(),
                f.getRoute().getDestinationAirport().getIataCode(),
                f.getRoute().getDestinationAirport().getCity(),
                r.getSeat().getSeatNumber(),
                r.getSeat().getCabinClass().name(),
                r.getSequenceNumber(),
                bp.getBoardingGroup(),
                gate,
                f.getScheduledDepartureTime(),
                bp.getBoardingTime(),
                bp.getGateClosingTime(),
                bp.getBarcodeData(),
                bp.getElectronicTicketNumber(),
                r.getBaggageCount()
        );
    }
}
