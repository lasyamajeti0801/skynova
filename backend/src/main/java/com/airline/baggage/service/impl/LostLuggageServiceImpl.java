package com.airline.baggage.service.impl;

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
import com.airline.baggage.service.LostLuggageService;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class LostLuggageServiceImpl implements LostLuggageService {

    private static final AtomicLong PIR_SEQUENCE = new AtomicLong(System.currentTimeMillis() % 100000);

    private final LostLuggageClaimRepository claimRepository;
    private final BaggageItemRepository baggageRepository;
    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public LostLuggageServiceImpl(
            LostLuggageClaimRepository claimRepository,
            BaggageItemRepository baggageRepository,
            BookingRepository bookingRepository,
            PassengerRepository passengerRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.claimRepository = claimRepository;
        this.baggageRepository = baggageRepository;
        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public LostLuggageClaimDto fileClaim(FilePirClaimRequest request) {
        Booking booking = bookingRepository.findByPnr(request.getPnr().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", request.getPnr()));

        Passenger passenger = passengerRepository.findById(request.getPassengerId())
                .orElseThrow(() -> new ResourceNotFoundException("Passenger", "id", request.getPassengerId()));

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        BaggageItem baggage = null;
        if (request.getTagNumber() != null && !request.getTagNumber().trim().isEmpty()) {
            Optional<BaggageItem> bagOpt = baggageRepository.findByTagNumber(request.getTagNumber().trim());
            if (bagOpt.isPresent()) {
                baggage = bagOpt.get();
                baggage.setStatus(BaggageStatus.LOST);
                baggageRepository.save(baggage);
            }
        }

        // Standard IATA PIR Reference Format: DEST-CARRIER-SEQ (e.g. LHR-SF-10042)
        String destIata = flight.getRoute().getDestinationAirport().getIataCode();
        String carrierIata = flight.getAirline().getIataCode();
        String pirRef = destIata + "-" + carrierIata + "-" + String.format("%05d", PIR_SEQUENCE.incrementAndGet());

        LostLuggageClaim claim = new LostLuggageClaim(
                pirRef,
                baggage,
                booking,
                passenger,
                flight,
                request.getBagDescription(),
                request.getDeliveryAddress(),
                request.getContactPhone()
        );
        LostLuggageClaim saved = claimRepository.save(claim);

        auditService.logAction(
                "FILE_PIR_CLAIM",
                "LostLuggageClaim",
                saved.getId().toString(),
                null,
                "Filed Property Irregularity Report " + pirRef + " for PNR " + booking.getPnr(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public LostLuggageClaimDto updateClaimStatus(String pirReference, UpdatePirStatusRequest request) {
        LostLuggageClaim claim = claimRepository.findByPirReference(pirReference.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("LostLuggageClaim", "pirReference", pirReference));

        PirClaimStatus oldStatus = claim.getClaimStatus();
        claim.setClaimStatus(request.getStatus());

        if (request.getStatus() == PirClaimStatus.RESOLVED || request.getStatus() == PirClaimStatus.COMPENSATED) {
            claim.setResolvedAt(Instant.now());
        }

        if (request.getCompensationAmount() != null) {
            claim.setCompensationAmount(request.getCompensationAmount());
        }

        // If resolved and baggage exists, restore status
        if (request.getStatus() == PirClaimStatus.RESOLVED && claim.getBaggage() != null) {
            claim.getBaggage().setStatus(BaggageStatus.CAROUSEL_DELIVERED);
            baggageRepository.save(claim.getBaggage());
        }

        LostLuggageClaim saved = claimRepository.save(claim);

        auditService.logAction(
                "UPDATE_PIR_STATUS",
                "LostLuggageClaim",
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
    public LostLuggageClaimDto getClaimByReference(String pirReference) {
        LostLuggageClaim claim = claimRepository.findByPirReference(pirReference.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("LostLuggageClaim", "pirReference", pirReference));
        return toDto(claim);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LostLuggageClaimDto> getClaimsByBooking(String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "pnr", pnr));

        return claimRepository.findByBookingId(booking.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    private LostLuggageClaimDto toDto(LostLuggageClaim c) {
        String tag = c.getBaggage() != null ? c.getBaggage().getTagNumber() : "UNTAGGED";
        return new LostLuggageClaimDto(
                c.getId(),
                c.getPirReference(),
                tag,
                c.getBooking().getPnr(),
                c.getPassenger().getFullName(),
                c.getFlight().getFlightNumber(),
                c.getClaimStatus(),
                c.getBagDescription(),
                c.getDeliveryAddress(),
                c.getContactPhone(),
                c.getCompensationAmount(),
                c.getFiledAt(),
                c.getResolvedAt()
        );
    }
}
