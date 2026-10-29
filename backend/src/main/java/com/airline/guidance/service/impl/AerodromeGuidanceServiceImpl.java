package com.airline.guidance.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.guidance.dto.AerodromeSurfaceNodeDto;
import com.airline.guidance.dto.AerodromeTaxiClearanceDto;
import com.airline.guidance.dto.IssueTaxiClearanceRequest;
import com.airline.guidance.entity.AerodromeSurfaceNode;
import com.airline.guidance.entity.AerodromeTaxiClearance;
import com.airline.guidance.enums.TaxiClearanceStatus;
import com.airline.guidance.repository.AerodromeSurfaceNodeRepository;
import com.airline.guidance.repository.AerodromeTaxiClearanceRepository;
import com.airline.guidance.service.AerodromeGuidanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AerodromeGuidanceServiceImpl implements AerodromeGuidanceService {

    private final AerodromeSurfaceNodeRepository nodeRepository;
    private final AerodromeTaxiClearanceRepository clearanceRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public AerodromeGuidanceServiceImpl(
            AerodromeSurfaceNodeRepository nodeRepository,
            AerodromeTaxiClearanceRepository clearanceRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.nodeRepository = nodeRepository;
        this.clearanceRepository = clearanceRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AerodromeSurfaceNodeDto> getSurfaceNodesByAirport(Long airportId) {
        return nodeRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public AerodromeSurfaceNodeDto toggleStopBar(Long nodeId, boolean illuminate) {
        AerodromeSurfaceNode node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new ResourceNotFoundException("AerodromeSurfaceNode", "id", nodeId));

        node.setStopbarIlluminated(illuminate);
        AerodromeSurfaceNode saved = nodeRepository.save(node);

        auditService.logAction(
                "TOGGLE_AERO_STOPBAR",
                "AerodromeSurfaceNode",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Toggled stopbar at " + node.getNodeIdentifier() + " to " + (illuminate ? "RED ILLUMINATED" : "DE-ILLUMINATED"),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public AerodromeTaxiClearanceDto issueTaxiClearance(IssueTaxiClearanceRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        String code = "TXC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        AerodromeTaxiClearance clearance = new AerodromeTaxiClearance(
                code,
                flight,
                request.getOriginNode(),
                request.getDestinationNode(),
                request.getRoutingPath(),
                request.getAssignedTransponderModeS(),
                request.getAssignedPushbackHeading(),
                TaxiClearanceStatus.ISSUED,
                request.getControllerCallsign()
        );

        AerodromeTaxiClearance saved = clearanceRepository.save(clearance);

        auditService.logAction(
                "ISSUE_TAXI_CLEARANCE",
                "AerodromeTaxiClearance",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Issued taxi clearance " + code + " for Flight " + flight.getFlightNumber() + " via " + request.getRoutingPath(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public AerodromeTaxiClearanceDto updateClearanceStatus(String clearanceCode, TaxiClearanceStatus status) {
        AerodromeTaxiClearance clearance = clearanceRepository.findByClearanceCode(clearanceCode)
                .orElseThrow(() -> new ResourceNotFoundException("AerodromeTaxiClearance", "clearanceCode", clearanceCode));

        clearance.setClearanceStatus(status);
        AerodromeTaxiClearance saved = clearanceRepository.save(clearance);

        auditService.logAction(
                "UPDATE_TAXI_CLEARANCE_STATUS",
                "AerodromeTaxiClearance",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Updated taxi clearance " + clearanceCode + " status to " + status,
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AerodromeTaxiClearanceDto> getClearancesByFlight(Long flightId) {
        return clearanceRepository.findByFlightId(flightId).stream()
                .map(this::toDto)
                .toList();
    }

    private AerodromeSurfaceNodeDto toDto(AerodromeSurfaceNode n) {
        return new AerodromeSurfaceNodeDto(
                n.getId(),
                n.getAirport().getId(),
                n.getAirport().getIataCode(),
                n.getNodeIdentifier(),
                n.getNodeType(),
                n.getNodeType().getDescription(),
                n.getLatitude(),
                n.getLongitude(),
                n.isCat3StopbarEquipped(),
                n.isStopbarIlluminated()
        );
    }

    private AerodromeTaxiClearanceDto toDto(AerodromeTaxiClearance c) {
        return new AerodromeTaxiClearanceDto(
                c.getId(),
                c.getClearanceCode(),
                c.getFlight().getId(),
                c.getFlight().getFlightNumber(),
                c.getOriginNode(),
                c.getDestinationNode(),
                c.getRoutingPath(),
                c.getAssignedTransponderModeS(),
                c.getAssignedPushbackHeading(),
                c.getClearanceStatus(),
                c.getControllerCallsign()
        );
    }
}
