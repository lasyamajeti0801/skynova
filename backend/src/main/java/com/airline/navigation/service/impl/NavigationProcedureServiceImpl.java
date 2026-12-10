package com.airline.navigation.service.impl;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.navigation.dto.CreateNavigationProcedureRequest;
import com.airline.navigation.dto.NavigationProcedureDto;
import com.airline.navigation.dto.NavigationProcedureWaypointDto;
import com.airline.navigation.entity.NavigationProcedure;
import com.airline.navigation.entity.NavigationProcedureWaypoint;
import com.airline.navigation.enums.NavigationProcedureType;
import com.airline.navigation.repository.NavigationProcedureRepository;
import com.airline.navigation.service.NavigationProcedureService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NavigationProcedureServiceImpl implements NavigationProcedureService {

    private final NavigationProcedureRepository procedureRepository;
    private final AirportRepository airportRepository;
    private final AuditService auditService;

    public NavigationProcedureServiceImpl(
            NavigationProcedureRepository procedureRepository,
            AirportRepository airportRepository,
            AuditService auditService) {
        this.procedureRepository = procedureRepository;
        this.airportRepository = airportRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NavigationProcedureDto> getProceduresByAirport(Long airportId) {
        return procedureRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NavigationProcedureDto> getProceduresByAirportAndType(Long airportId, NavigationProcedureType type) {
        return procedureRepository.findByAirportIdAndProcedureType(airportId, type).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NavigationProcedureDto getProcedureById(Long procedureId) {
        NavigationProcedure proc = procedureRepository.findById(procedureId)
                .orElseThrow(() -> new ResourceNotFoundException("NavigationProcedure", "id", procedureId));
        return toDto(proc);
    }

    @Override
    @Transactional
    public NavigationProcedureDto createProcedure(CreateNavigationProcedureRequest request) {
        Airport airport = airportRepository.findById(request.getAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getAirportId()));

        if (procedureRepository.findByAirportIdAndProcedureNameAndProcedureType(
                request.getAirportId(), request.getProcedureName(), request.getProcedureType()).isPresent()) {
            throw new ConflictException("Procedure with name " + request.getProcedureName() + " already exists for airport " + airport.getIataCode());
        }

        NavigationProcedure proc = new NavigationProcedure(
                airport,
                request.getProcedureName(),
                request.getProcedureType(),
                request.getRunwayIdentifier(),
                request.getTransitionAltitudeFeet(),
                request.getInitialAssignedAltitude()
        );

        NavigationProcedure saved = procedureRepository.save(proc);

        auditService.logAction(
                "CREATE_NAV_PROCEDURE",
                "NavigationProcedure",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Created " + request.getProcedureType() + " procedure " + request.getProcedureName() + " for " + airport.getIataCode(),
                null,
                null
        );

        return toDto(saved);
    }

    private NavigationProcedureDto toDto(NavigationProcedure p) {
        List<NavigationProcedureWaypointDto> wpDtos = p.getWaypoints() != null
                ? p.getWaypoints().stream().map(this::toWaypointDto).toList()
                : List.of();

        return new NavigationProcedureDto(
                p.getId(),
                p.getAirport().getId(),
                p.getAirport().getIataCode(),
                p.getProcedureName(),
                p.getProcedureType(),
                p.getProcedureType().getDescription(),
                p.getRunwayIdentifier(),
                p.getTransitionAltitudeFeet(),
                p.getInitialAssignedAltitude(),
                wpDtos
        );
    }

    private NavigationProcedureWaypointDto toWaypointDto(NavigationProcedureWaypoint w) {
        return new NavigationProcedureWaypointDto(
                w.getId(),
                w.getSequenceNumber(),
                w.getFixIdentifier(),
                w.getLatitude(),
                w.getLongitude(),
                w.getAltitudeConstraintFeet(),
                w.getSpeedLimitKnots(),
                w.isFlyoverFix()
        );
    }
}
