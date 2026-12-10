package com.airline.airline.service.impl;

import com.airline.airline.dto.AirlineBranchDto;
import com.airline.airline.dto.AirlineDto;
import com.airline.airline.dto.CreateAirlineRequest;
import com.airline.airline.entity.Airline;
import com.airline.airline.entity.AirlineBranch;
import com.airline.airline.enums.AirlineStatus;
import com.airline.airline.repository.AirlineBranchRepository;
import com.airline.airline.repository.AirlineRepository;
import com.airline.airline.service.AirlineService;
import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AirlineServiceImpl implements AirlineService {

    private final AirlineRepository airlineRepository;
    private final AirlineBranchRepository branchRepository;
    private final AirportRepository airportRepository;
    private final AuditService auditService;

    public AirlineServiceImpl(
            AirlineRepository airlineRepository,
            AirlineBranchRepository branchRepository,
            AirportRepository airportRepository,
            AuditService auditService) {
        this.airlineRepository = airlineRepository;
        this.branchRepository = branchRepository;
        this.airportRepository = airportRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AirlineDto> getAllAirlines(Pageable pageable) {
        Page<AirlineDto> page = airlineRepository.findAll(pageable).map(this::toAirlineDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AirlineDto> searchAirlines(String query, Pageable pageable) {
        Page<AirlineDto> page = airlineRepository.searchAirlines(query, pageable).map(this::toAirlineDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public AirlineDto getAirlineById(Long id) {
        Airline airline = airlineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airline", "id", id));
        return toAirlineDto(airline);
    }

    @Override
    @Transactional(readOnly = true)
    public AirlineDto getAirlineByIata(String iataCode) {
        Airline airline = airlineRepository.findByIataCode(iataCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Airline", "iataCode", iataCode));
        return toAirlineDto(airline);
    }

    @Override
    @Transactional
    public AirlineDto createAirline(CreateAirlineRequest request) {
        String iata = request.getIataCode().toUpperCase().trim();
        String icao = request.getIcaoCode().toUpperCase().trim();

        if (airlineRepository.existsByIataCode(iata)) {
            throw new ConflictException("Airline with IATA code " + iata + " already exists");
        }
        if (airlineRepository.existsByIcaoCode(icao)) {
            throw new ConflictException("Airline with ICAO code " + icao + " already exists");
        }

        Airline airline = new Airline(
                request.getName().trim(),
                iata,
                icao,
                request.getCallsign() != null ? request.getCallsign().trim() : null,
                request.getCountry().trim(),
                request.getLogoUrl()
        );

        Airline saved = airlineRepository.save(airline);

        auditService.logAction(
                "CREATE_AIRLINE",
                "Airline",
                saved.getId().toString(),
                null,
                "Registered new airline " + saved.getName() + " [" + saved.getIataCode() + "]",
                null,
                null
        );

        return toAirlineDto(saved);
    }

    @Override
    @Transactional
    public AirlineDto updateAirline(Long id, CreateAirlineRequest request) {
        Airline airline = airlineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airline", "id", id));

        airline.setName(request.getName().trim());
        airline.setCallsign(request.getCallsign() != null ? request.getCallsign().trim() : null);
        airline.setCountry(request.getCountry().trim());
        airline.setLogoUrl(request.getLogoUrl());

        Airline updated = airlineRepository.save(airline);

        auditService.logAction(
                "UPDATE_AIRLINE",
                "Airline",
                updated.getId().toString(),
                null,
                "Updated details for airline " + updated.getIataCode(),
                null,
                null
        );

        return toAirlineDto(updated);
    }

    @Override
    @Transactional
    public AirlineBranchDto createBranch(Long airlineId, Long airportId, String phone, String email, String manager) {
        Airline airline = airlineRepository.findById(airlineId)
                .orElseThrow(() -> new ResourceNotFoundException("Airline", "id", airlineId));
        Airport airport = airportRepository.findById(airportId)
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", airportId));

        if (branchRepository.existsByAirlineAndAirport(airline, airport)) {
            throw new ConflictException("A branch for " + airline.getName() + " already exists at " + airport.getIataCode());
        }

        AirlineBranch branch = new AirlineBranch(airline, airport, phone, email, manager);
        AirlineBranch saved = branchRepository.save(branch);

        return toBranchDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AirlineBranchDto> getBranchesByAirline(Long airlineId) {
        return branchRepository.findByAirlineId(airlineId).stream()
                .map(this::toBranchDto)
                .toList();
    }

    private AirlineDto toAirlineDto(Airline airline) {
        int fleetSize = airline.getAircraftList() != null ? airline.getAircraftList().size() : 0;
        int branchCount = airline.getBranches() != null ? airline.getBranches().size() : 0;

        return new AirlineDto(
                airline.getId(),
                airline.getName(),
                airline.getIataCode(),
                airline.getIcaoCode(),
                airline.getCallsign(),
                airline.getCountry(),
                airline.getLogoUrl(),
                airline.getStatus(),
                fleetSize,
                branchCount,
                airline.getCreatedAt()
        );
    }

    private AirlineBranchDto toBranchDto(AirlineBranch branch) {
        return new AirlineBranchDto(
                branch.getId(),
                branch.getAirline().getId(),
                branch.getAirline().getName(),
                branch.getAirport().getId(),
                branch.getAirport().getIataCode(),
                branch.getAirport().getName(),
                branch.getContactPhone(),
                branch.getContactEmail(),
                branch.getStationManager()
        );
    }
}
