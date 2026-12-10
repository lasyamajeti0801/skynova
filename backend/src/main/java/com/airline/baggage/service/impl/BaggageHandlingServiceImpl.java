package com.airline.baggage.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.baggage.dto.BaggageItemDto;
import com.airline.baggage.dto.BaggageTrackingDto;
import com.airline.baggage.dto.RegisterBaggageRequest;
import com.airline.baggage.dto.ScanBaggageRequest;
import com.airline.baggage.entity.BaggageItem;
import com.airline.baggage.entity.BaggageTrackingScan;
import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.baggage.repository.BaggageTrackingScanRepository;
import com.airline.baggage.service.BaggageHandlingService;
import com.airline.booking.entity.Passenger;
import com.airline.booking.repository.PassengerRepository;
import com.airline.checkin.entity.CheckInRecord;
import com.airline.checkin.repository.CheckInRecordRepository;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BaggageHandlingServiceImpl implements BaggageHandlingService {

    private static final AtomicLong TAG_SEQUENCE = new AtomicLong(System.currentTimeMillis() % 1000000);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final BaggageItemRepository baggageRepository;
    private final BaggageTrackingScanRepository trackingScanRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final CheckInRecordRepository checkInRecordRepository;
    private final AuditService auditService;

    public BaggageHandlingServiceImpl(
            BaggageItemRepository baggageRepository,
            BaggageTrackingScanRepository trackingScanRepository,
            PassengerRepository passengerRepository,
            FlightRepository flightRepository,
            CheckInRecordRepository checkInRecordRepository,
            AuditService auditService) {
        this.baggageRepository = baggageRepository;
        this.trackingScanRepository = trackingScanRepository;
        this.passengerRepository = passengerRepository;
        this.flightRepository = flightRepository;
        this.checkInRecordRepository = checkInRecordRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public BaggageItemDto registerBaggage(RegisterBaggageRequest request) {
        Passenger passenger = passengerRepository.findById(request.getPassengerId())
                .orElseThrow(() -> new ResourceNotFoundException("Passenger", "id", request.getPassengerId()));

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        CheckInRecord checkInRecord = null;
        if (request.getCheckInRecordId() != null) {
            checkInRecord = checkInRecordRepository.findById(request.getCheckInRecordId()).orElse(null);
        }

        // Generate standard 10-digit IATA baggage tag
        String tagNumber = String.format("000%07d", TAG_SEQUENCE.incrementAndGet() % 10000000);

        // Generate 96-bit Gen2 RFID EPC hex code
        String rfidEpc = "E2801160" + String.format("%08X", RANDOM.nextInt()) + String.format("%08X", RANDOM.nextInt());

        String carousel = request.getDestinationCarousel() != null ?
                request.getDestinationCarousel() : "CAROUSEL-" + (1 + (flight.getId() % 6));

        BaggageItem item = new BaggageItem(
                tagNumber,
                passenger,
                flight,
                checkInRecord,
                request.getWeightKg(),
                request.getCargoCompartment(),
                rfidEpc,
                carousel
        );
        BaggageItem saved = baggageRepository.save(item);

        // Initial scan entry
        BaggageTrackingScan scan = new BaggageTrackingScan(
                saved,
                BaggageStatus.CHECKED_IN,
                "Terminal Check-In Desk",
                "counter_agent",
                "Baggage checked and tag attached (" + request.getWeightKg() + " kg)"
        );
        trackingScanRepository.save(scan);

        auditService.logAction(
                "REGISTER_BAGGAGE",
                "BaggageItem",
                saved.getId().toString(),
                null,
                "Registered bag tag " + tagNumber + " (" + request.getWeightKg() + " kg) on flight " + flight.getFlightNumber(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public BaggageItemDto scanBaggage(ScanBaggageRequest request) {
        String query = request.getTagOrRfid().trim();
        Optional<BaggageItem> itemOpt = baggageRepository.findByTagNumber(query);
        if (itemOpt.isEmpty()) {
            itemOpt = baggageRepository.findByRfidEpc(query);
        }

        BaggageItem item = itemOpt.orElseThrow(
                () -> new ResourceNotFoundException("BaggageItem", "tagNumber/rfidEpc", query));

        BaggageStatus oldStatus = item.getStatus();
        item.setStatus(request.getStatus());
        item.setLastScannedLocation(request.getScannedLocation());
        item.setLastScannedAt(Instant.now());

        if (request.getCargoCompartment() != null) {
            item.setCargoCompartment(request.getCargoCompartment());
        }

        BaggageItem saved = baggageRepository.save(item);

        // Audit scan log
        BaggageTrackingScan scan = new BaggageTrackingScan(
                saved,
                request.getStatus(),
                request.getScannedLocation(),
                request.getScannedBy(),
                request.getComments()
        );
        trackingScanRepository.save(scan);

        auditService.logAction(
                "SCAN_BAGGAGE",
                "BaggageItem",
                saved.getId().toString(),
                oldStatus.name(),
                request.getStatus().name(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BaggageTrackingDto trackBaggageByTag(String tagNumber) {
        BaggageItem item = baggageRepository.findByTagNumber(tagNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("BaggageItem", "tagNumber", tagNumber));

        List<BaggageTrackingScan> scans = trackingScanRepository.findByBaggageIdOrderByScannedAtDesc(item.getId());

        int stageIndex = switch (item.getStatus()) {
            case CHECKED_IN -> 0;
            case SECURITY_SCREENED -> 1;
            case SORTED -> 2;
            case LOADED -> 3;
            case IN_TRANSIT -> 4;
            case UNLOADED -> 5;
            case CAROUSEL_DELIVERED -> 6;
            case LOST, DAMAGED -> -1;
        };

        List<BaggageTrackingDto.ScanEventDto> scanDtos = scans.stream()
                .map(s -> new BaggageTrackingDto.ScanEventDto(
                        s.getId(),
                        s.getStatus(),
                        s.getScannedLocation(),
                        s.getScannedBy(),
                        s.getScannedAt(),
                        s.getComments()
                ))
                .toList();

        return new BaggageTrackingDto(toDto(item), stageIndex, scanDtos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaggageItemDto> getBaggageByPnr(String pnr) {
        return baggageRepository.findByBookingPnr(pnr.trim().toUpperCase()).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaggageItemDto> getBaggageByFlight(Long flightId) {
        return baggageRepository.findByFlightId(flightId).stream()
                .map(this::toDto)
                .toList();
    }

    private BaggageItemDto toDto(BaggageItem b) {
        return new BaggageItemDto(
                b.getId(),
                b.getTagNumber(),
                b.getPassenger().getId(),
                b.getPassenger().getFullName(),
                b.getPassenger().getBooking().getPnr(),
                b.getFlight().getId(),
                b.getFlight().getFlightNumber(),
                b.getWeightKg(),
                b.getStatus(),
                b.getCargoCompartment(),
                b.getRfidEpc(),
                b.getDestinationCarousel(),
                b.getLastScannedAt(),
                b.getLastScannedLocation()
        );
    }
}
