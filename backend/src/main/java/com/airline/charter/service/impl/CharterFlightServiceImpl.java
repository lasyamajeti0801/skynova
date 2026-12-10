package com.airline.charter.service.impl;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.charter.dto.CharterAircraftDto;
import com.airline.charter.dto.CharterQuoteDto;
import com.airline.charter.dto.RequestCharterQuoteRequest;
import com.airline.charter.entity.CharterAircraft;
import com.airline.charter.entity.CharterQuote;
import com.airline.charter.enums.CharterQuoteStatus;
import com.airline.charter.repository.CharterAircraftRepository;
import com.airline.charter.repository.CharterQuoteRepository;
import com.airline.charter.service.CharterFlightService;
import com.airline.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class CharterFlightServiceImpl implements CharterFlightService {

    private final CharterAircraftRepository aircraftRepository;
    private final CharterQuoteRepository quoteRepository;
    private final AirportRepository airportRepository;
    private final AuditService auditService;

    public CharterFlightServiceImpl(
            CharterAircraftRepository aircraftRepository,
            CharterQuoteRepository quoteRepository,
            AirportRepository airportRepository,
            AuditService auditService) {
        this.aircraftRepository = aircraftRepository;
        this.quoteRepository = quoteRepository;
        this.airportRepository = airportRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CharterAircraftDto> getAvailableFleet() {
        return aircraftRepository.findByIsAvailableTrue().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CharterQuoteDto createQuote(RequestCharterQuoteRequest request) {
        CharterAircraft aircraft = aircraftRepository.findById(request.getCharterAircraftId())
                .orElseThrow(() -> new ResourceNotFoundException("CharterAircraft", "id", request.getCharterAircraftId()));

        Airport departure = airportRepository.findById(request.getDepartureAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getDepartureAirportId()));

        Airport arrival = airportRepository.findById(request.getArrivalAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getArrivalAirportId()));

        BigDecimal baseCost = aircraft.getHourlyCharterRate().multiply(request.getFlightHoursEstimated()).setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal fboFees = new BigDecimal("2800.00");
        BigDecimal cateringFees = new BigDecimal("1500.00");
        BigDecimal total = baseCost.add(fboFees).add(cateringFees).setScale(2, java.math.RoundingMode.HALF_UP);

        String quoteNumber = "CHQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        CharterQuote quote = new CharterQuote(
                quoteNumber,
                request.getClientName(),
                request.getClientEmail(),
                aircraft,
                departure,
                arrival,
                request.getFlightDate(),
                request.getFlightHoursEstimated(),
                baseCost,
                fboFees,
                cateringFees,
                total,
                CharterQuoteStatus.PROPOSED
        );

        CharterQuote saved = quoteRepository.save(quote);

        auditService.logAction(
                "CREATE_CHARTER_QUOTE",
                "CharterQuote",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Generated charter quote " + quoteNumber + " for " + request.getClientName() + " ($" + total + ")",
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CharterQuoteDto getQuoteByNumber(String quoteNumber) {
        CharterQuote quote = quoteRepository.findByQuoteNumber(quoteNumber)
                .orElseThrow(() -> new ResourceNotFoundException("CharterQuote", "quoteNumber", quoteNumber));
        return toDto(quote);
    }

    @Override
    @Transactional
    public CharterQuoteDto acceptQuote(String quoteNumber) {
        CharterQuote quote = quoteRepository.findByQuoteNumber(quoteNumber)
                .orElseThrow(() -> new ResourceNotFoundException("CharterQuote", "quoteNumber", quoteNumber));

        quote.setQuoteStatus(CharterQuoteStatus.ACCEPTED);
        CharterQuote saved = quoteRepository.save(quote);

        auditService.logAction(
                "ACCEPT_CHARTER_QUOTE",
                "CharterQuote",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Accepted charter quotation " + quoteNumber,
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CharterQuoteDto> getQuotesByClient(String clientEmail) {
        return quoteRepository.findByClientEmail(clientEmail).stream()
                .map(this::toDto)
                .toList();
    }

    private CharterAircraftDto toDto(CharterAircraft a) {
        return new CharterAircraftDto(
                a.getId(),
                a.getTailNumber(),
                a.getAircraftModel(),
                a.getCabinSeatingCapacity(),
                a.getHourlyCharterRate(),
                a.getRangeNauticalMiles(),
                a.getHomeBaseAirport().getId(),
                a.getHomeBaseAirport().getIataCode(),
                a.isAvailable()
        );
    }

    private CharterQuoteDto toDto(CharterQuote q) {
        return new CharterQuoteDto(
                q.getId(),
                q.getQuoteNumber(),
                q.getClientName(),
                q.getClientEmail(),
                q.getCharterAircraft().getId(),
                q.getCharterAircraft().getAircraftModel(),
                q.getCharterAircraft().getTailNumber(),
                q.getDepartureAirport().getId(),
                q.getDepartureAirport().getIataCode(),
                q.getArrivalAirport().getId(),
                q.getArrivalAirport().getIataCode(),
                q.getFlightDate(),
                q.getFlightHoursEstimated(),
                q.getBaseCharterCost(),
                q.getFboHandlingFees(),
                q.getGourmetCateringFees(),
                q.getTotalCharterPrice(),
                q.getQuoteStatus()
        );
    }
}
