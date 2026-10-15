package com.airline.atc.service.impl;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.atc.dto.AcdmMilestoneDto;
import com.airline.atc.dto.AirportSlotAllocationDto;
import com.airline.atc.dto.AirportTaxiwayNodeDto;
import com.airline.atc.dto.ApronMovementClearanceDto;
import com.airline.atc.dto.GroundMovementRadarDto;
import com.airline.atc.dto.IssueClearanceRequest;
import com.airline.atc.dto.UpdateAcdmRequest;
import com.airline.atc.entity.AcdmMilestone;
import com.airline.atc.entity.AirportSlotAllocation;
import com.airline.atc.entity.AirportTaxiwayNode;
import com.airline.atc.entity.ApronMovementClearance;
import com.airline.atc.enums.ClearanceStatus;
import com.airline.atc.enums.ClearanceType;
import com.airline.atc.repository.AcdmMilestoneRepository;
import com.airline.atc.repository.AirportSlotAllocationRepository;
import com.airline.atc.repository.AirportTaxiwayNodeRepository;
import com.airline.atc.repository.ApronMovementClearanceRepository;
import com.airline.atc.service.AtcGroundService;
import com.airline.audit.service.AuditService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AtcGroundServiceImpl implements AtcGroundService {

    private final AirportTaxiwayNodeRepository nodeRepository;
    private final ApronMovementClearanceRepository clearanceRepository;
    private final AcdmMilestoneRepository acdmRepository;
    private final AirportSlotAllocationRepository slotRepository;
    private final AirportRepository airportRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public AtcGroundServiceImpl(
            AirportTaxiwayNodeRepository nodeRepository,
            ApronMovementClearanceRepository clearanceRepository,
            AcdmMilestoneRepository acdmRepository,
            AirportSlotAllocationRepository slotRepository,
            AirportRepository airportRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.nodeRepository = nodeRepository;
        this.clearanceRepository = clearanceRepository;
        this.acdmRepository = acdmRepository;
        this.slotRepository = slotRepository;
        this.airportRepository = airportRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public GroundMovementRadarDto getGroundRadar(Long airportId) {
        Airport airport = airportRepository.findById(airportId)
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", airportId));

        List<AirportTaxiwayNodeDto> nodes = nodeRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();

        // Sample clearances for active radar display
        List<ApronMovementClearance> allClearances = clearanceRepository.findAll();
        List<ApronMovementClearanceDto> activeClearances = allClearances.stream()
                .filter(c -> c.getStatus() == ClearanceStatus.ISSUED || c.getStatus() == ClearanceStatus.ACKNOWLEDGED)
                .map(this::toDto)
                .toList();

        int taxiOut = (int) activeClearances.stream().filter(c -> c.getClearanceType() == ClearanceType.TAXI_OUTBOUND).count();
        int taxiIn = (int) activeClearances.stream().filter(c -> c.getClearanceType() == ClearanceType.TAXI_INBOUND).count();
        int holdShort = (int) activeClearances.stream().filter(c -> c.getClearanceType() == ClearanceType.HOLD_SHORT).count();

        return new GroundMovementRadarDto(
                airport.getId(),
                airport.getIataCode(),
                airport.getName(),
                nodes,
                activeClearances,
                activeClearances.size(),
                taxiOut,
                taxiIn,
                holdShort
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AirportTaxiwayNodeDto> getTaxiwayNodes(Long airportId) {
        return nodeRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ApronMovementClearanceDto issueClearance(IssueClearanceRequest request, String controllerName) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        ApronMovementClearance clearance = new ApronMovementClearance(
                flight,
                request.getClearanceType(),
                request.getAssignedRoute(),
                controllerName != null ? controllerName : "Ground Controller Tower",
                request.getAssignedFrequency() != null ? request.getAssignedFrequency() : "121.900 MHz",
                request.getTransponderSquawk() != null ? request.getTransponderSquawk() : "4721"
        );

        ApronMovementClearance saved = clearanceRepository.save(clearance);

        auditService.logAction(
                "ISSUE_ATC_CLEARANCE",
                "ApronMovementClearance",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Issued " + request.getClearanceType() + " for flight " + flight.getFlightNumber() + " via " + request.getAssignedRoute(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApronMovementClearanceDto> getClearancesForFlight(Long flightId) {
        return clearanceRepository.findByFlightIdOrderByIssuedAtDesc(flightId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public AcdmMilestoneDto getOrCreateAcdmMilestone(Long flightId) {
        return acdmRepository.findByFlightId(flightId)
                .map(this::toDto)
                .orElseGet(() -> {
                    Flight flight = flightRepository.findById(flightId)
                            .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

                    Instant sobt = flight.getScheduledDepartureTime() != null ? flight.getScheduledDepartureTime() : Instant.now().plusSeconds(3600);
                    AcdmMilestone milestone = new AcdmMilestone(flight, sobt);
                    AcdmMilestone saved = acdmRepository.save(milestone);
                    return toDto(saved);
                });
    }

    @Override
    @Transactional
    public AcdmMilestoneDto updateAcdmMilestones(Long flightId, UpdateAcdmRequest request) {
        AcdmMilestone milestone = acdmRepository.findByFlightId(flightId)
                .orElseGet(() -> {
                    Flight flight = flightRepository.findById(flightId)
                            .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));
                    return new AcdmMilestone(flight, flight.getScheduledDepartureTime() != null ? flight.getScheduledDepartureTime() : Instant.now());
                });

        if (request.getTobt() != null) milestone.setTobt(request.getTobt());
        if (request.getTsat() != null) milestone.setTsat(request.getTsat());
        if (request.getTtot() != null) milestone.setTtot(request.getTtot());
        if (request.getAsat() != null) milestone.setAsat(request.getAsat());
        if (request.getAobt() != null) milestone.setAobt(request.getAobt());
        if (request.getAtot() != null) milestone.setAtot(request.getAtot());
        if (request.getTaxiOutDurationMinutes() != null) milestone.setTaxiOutDurationMinutes(request.getTaxiOutDurationMinutes());
        if (request.getDeicingRequired() != null) milestone.setDeicingRequired(request.getDeicingRequired());

        AcdmMilestone saved = acdmRepository.save(milestone);
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AirportSlotAllocationDto> getSlots(Long airportId, String season) {
        List<AirportSlotAllocation> slots = season != null && !season.isBlank()
                ? slotRepository.findByAirportIdAndSeason(airportId, season)
                : slotRepository.findByAirportId(airportId);

        return slots.stream()
                .map(this::toDto)
                .toList();
    }

    private AirportTaxiwayNodeDto toDto(AirportTaxiwayNode n) {
        return new AirportTaxiwayNodeDto(
                n.getId(),
                n.getAirport().getId(),
                n.getAirport().getIataCode(),
                n.getNodeIdentifier(),
                n.getNodeType(),
                n.getLatitude(),
                n.getLongitude(),
                n.getConnectedNodeIds(),
                n.getMaxWingspanMeters()
        );
    }

    private ApronMovementClearanceDto toDto(ApronMovementClearance c) {
        return new ApronMovementClearanceDto(
                c.getId(),
                c.getFlight().getId(),
                c.getFlight().getFlightNumber(),
                c.getClearanceType(),
                c.getClearanceType().getDescription(),
                c.getAssignedRoute(),
                c.getIssuedByController(),
                c.getAssignedFrequency(),
                c.getTransponderSquawk(),
                c.getStatus(),
                c.getIssuedAt()
        );
    }

    private AcdmMilestoneDto toDto(AcdmMilestone m) {
        return new AcdmMilestoneDto(
                m.getId(),
                m.getFlight().getId(),
                m.getFlight().getFlightNumber(),
                m.getSobt(),
                m.getEobt(),
                m.getTobt(),
                m.getTsat(),
                m.getTtot(),
                m.getAsat(),
                m.getAobt(),
                m.getAtot(),
                m.getTaxiOutDurationMinutes(),
                m.isDeicingRequired()
        );
    }

    private AirportSlotAllocationDto toDto(AirportSlotAllocation s) {
        return new AirportSlotAllocationDto(
                s.getId(),
                s.getAirport().getId(),
                s.getAirport().getIataCode(),
                s.getAirline().getId(),
                s.getAirline().getIataCode(),
                s.getAirline().getName(),
                s.getSlotTime(),
                s.getMovementType(),
                s.getSeason(),
                s.isHistoricalPrecedence(),
                s.getStatus()
        );
    }
}
