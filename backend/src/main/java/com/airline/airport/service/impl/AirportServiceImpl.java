package com.airline.airport.service.impl;

import com.airline.airport.dto.AirportDto;
import com.airline.airport.dto.CreateAirportRequest;
import com.airline.airport.dto.CreateGateRequest;
import com.airline.airport.dto.CreateRunwayRequest;
import com.airline.airport.dto.CreateTerminalRequest;
import com.airline.airport.dto.GateDto;
import com.airline.airport.dto.RunwayDto;
import com.airline.airport.dto.RunwayMaintenanceRequest;
import com.airline.airport.dto.TerminalDto;
import com.airline.airport.entity.Airport;
import com.airline.airport.entity.Gate;
import com.airline.airport.entity.Runway;
import com.airline.airport.entity.RunwayMaintenanceWindow;
import com.airline.airport.entity.Terminal;
import com.airline.airport.enums.GateStatus;
import com.airline.airport.enums.RunwayStatus;
import com.airline.airport.repository.AirportRepository;
import com.airline.airport.repository.GateRepository;
import com.airline.airport.repository.RunwayMaintenanceWindowRepository;
import com.airline.airport.repository.RunwayRepository;
import com.airline.airport.repository.TerminalRepository;
import com.airline.airport.service.AirportService;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AirportServiceImpl implements AirportService {

    private final AirportRepository airportRepository;
    private final TerminalRepository terminalRepository;
    private final GateRepository gateRepository;
    private final RunwayRepository runwayRepository;
    private final RunwayMaintenanceWindowRepository maintenanceWindowRepository;
    private final AuditService auditService;

    public AirportServiceImpl(
            AirportRepository airportRepository,
            TerminalRepository terminalRepository,
            GateRepository gateRepository,
            RunwayRepository runwayRepository,
            RunwayMaintenanceWindowRepository maintenanceWindowRepository,
            AuditService auditService) {
        this.airportRepository = airportRepository;
        this.terminalRepository = terminalRepository;
        this.gateRepository = gateRepository;
        this.runwayRepository = runwayRepository;
        this.maintenanceWindowRepository = maintenanceWindowRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AirportDto> getAllAirports(Pageable pageable) {
        Page<AirportDto> page = airportRepository.findAll(pageable).map(this::toAirportDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AirportDto> searchAirports(String query, Pageable pageable) {
        Page<AirportDto> page = airportRepository.searchAirports(query, pageable).map(this::toAirportDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public AirportDto getAirportById(Long id) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", id));
        return toAirportDto(airport);
    }

    @Override
    @Transactional(readOnly = true)
    public AirportDto getAirportByIata(String iataCode) {
        Airport airport = airportRepository.findByIataCode(iataCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "iataCode", iataCode));
        return toAirportDto(airport);
    }

    @Override
    @Transactional
    public AirportDto createAirport(CreateAirportRequest request) {
        String iata = request.getIataCode().toUpperCase().trim();
        String icao = request.getIcaoCode().toUpperCase().trim();

        if (airportRepository.existsByIataCode(iata)) {
            throw new ConflictException("Airport with IATA code " + iata + " already registered");
        }
        if (airportRepository.existsByIcaoCode(icao)) {
            throw new ConflictException("Airport with ICAO code " + icao + " already registered");
        }

        Airport airport = new Airport(
                request.getName().trim(),
                iata,
                icao,
                request.getCity().trim(),
                request.getCountry().trim(),
                request.getTimezone().trim(),
                request.getLatitude(),
                request.getLongitude()
        );

        Airport saved = airportRepository.save(airport);

        auditService.logAction(
                "CREATE_AIRPORT",
                "Airport",
                saved.getId().toString(),
                null,
                "Registered new airport " + saved.getIataCode() + " (" + saved.getName() + ")",
                null,
                null
        );

        return toAirportDto(saved);
    }

    @Override
    @Transactional
    public AirportDto updateAirport(Long id, CreateAirportRequest request) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", id));

        airport.setName(request.getName().trim());
        airport.setCity(request.getCity().trim());
        airport.setCountry(request.getCountry().trim());
        airport.setTimezone(request.getTimezone().trim());
        airport.setLatitude(request.getLatitude());
        airport.setLongitude(request.getLongitude());

        Airport updated = airportRepository.save(airport);

        auditService.logAction(
                "UPDATE_AIRPORT",
                "Airport",
                updated.getId().toString(),
                null,
                "Updated metadata for airport " + updated.getIataCode(),
                null,
                null
        );

        return toAirportDto(updated);
    }

    @Override
    @Transactional
    public TerminalDto createTerminal(CreateTerminalRequest request) {
        Airport airport = airportRepository.findById(request.getAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getAirportId()));

        String name = request.getName().trim();
        if (terminalRepository.existsByAirportAndName(airport, name)) {
            throw new ConflictException("Terminal '" + name + "' already exists at " + airport.getIataCode());
        }

        Terminal terminal = new Terminal(airport, name, request.getDescription());
        Terminal saved = terminalRepository.save(terminal);

        return toTerminalDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TerminalDto> getTerminalsByAirport(Long airportId) {
        return terminalRepository.findByAirportId(airportId).stream()
                .map(this::toTerminalDto)
                .toList();
    }

    @Override
    @Transactional
    public GateDto createGate(CreateGateRequest request) {
        Terminal terminal = terminalRepository.findById(request.getTerminalId())
                .orElseThrow(() -> new ResourceNotFoundException("Terminal", "id", request.getTerminalId()));

        String gateNum = request.getGateNumber().toUpperCase().trim();
        if (gateRepository.existsByTerminalAndGateNumber(terminal, gateNum)) {
            throw new ConflictException("Gate " + gateNum + " already exists in " + terminal.getName());
        }

        Gate gate = new Gate(terminal, gateNum, request.getStatus());
        Gate saved = gateRepository.save(gate);

        return toGateDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GateDto> getGatesByTerminal(Long terminalId) {
        return gateRepository.findByTerminalId(terminalId).stream()
                .map(this::toGateDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GateDto> getGatesByAirport(Long airportId) {
        return gateRepository.findByTerminalAirportId(airportId).stream()
                .map(this::toGateDto)
                .toList();
    }

    @Override
    @Transactional
    public GateDto updateGateStatus(Long gateId, GateStatus status) {
        Gate gate = gateRepository.findById(gateId)
                .orElseThrow(() -> new ResourceNotFoundException("Gate", "id", gateId));

        gate.setStatus(status);
        Gate updated = gateRepository.save(gate);

        return toGateDto(updated);
    }

    @Override
    @Transactional
    public RunwayDto createRunway(CreateRunwayRequest request) {
        Airport airport = airportRepository.findById(request.getAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getAirportId()));

        String identifier = request.getRunwayIdentifier().toUpperCase().trim();
        if (runwayRepository.existsByAirportAndRunwayIdentifier(airport, identifier)) {
            throw new ConflictException("Runway " + identifier + " already registered for " + airport.getIataCode());
        }

        Runway runway = new Runway(airport, identifier, request.getLengthMeters(), request.getSurfaceType(), request.getStatus());
        Runway saved = runwayRepository.save(runway);

        return toRunwayDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RunwayDto> getRunwaysByAirport(Long airportId) {
        return runwayRepository.findByAirportId(airportId).stream()
                .map(this::toRunwayDto)
                .toList();
    }

    @Override
    @Transactional
    public void scheduleRunwayMaintenance(RunwayMaintenanceRequest request) {
        Runway runway = runwayRepository.findById(request.getRunwayId())
                .orElseThrow(() -> new ResourceNotFoundException("Runway", "id", request.getRunwayId()));

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessRuleException("Maintenance end time must be strictly after start time");
        }

        List<RunwayMaintenanceWindow> conflicts = maintenanceWindowRepository.findConflictingWindows(
                runway.getId(), request.getStartTime(), request.getEndTime());

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Runway maintenance window overlaps with an already scheduled maintenance slot");
        }

        RunwayMaintenanceWindow window = new RunwayMaintenanceWindow(
                runway, request.getStartTime(), request.getEndTime(), request.getReason().trim());
        maintenanceWindowRepository.save(window);

        auditService.logAction(
                "SCHEDULE_RUNWAY_MAINTENANCE",
                "Runway",
                runway.getId().toString(),
                null,
                "Scheduled maintenance window on runway " + runway.getRunwayIdentifier() + " from " + request.getStartTime() + " to " + request.getEndTime(),
                null,
                null
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRunwayAvailable(Long runwayId, Instant start, Instant end) {
        Runway runway = runwayRepository.findById(runwayId)
                .orElseThrow(() -> new ResourceNotFoundException("Runway", "id", runwayId));

        if (runway.getStatus() != RunwayStatus.OPERATIONAL) {
            return false;
        }

        return !maintenanceWindowRepository.hasActiveMaintenance(runwayId, start, end);
    }

    private AirportDto toAirportDto(Airport airport) {
        int terminalCount = airport.getTerminals() != null ? airport.getTerminals().size() : 0;
        int runwayCount = airport.getRunways() != null ? airport.getRunways().size() : 0;

        return new AirportDto(
                airport.getId(),
                airport.getName(),
                airport.getIataCode(),
                airport.getIcaoCode(),
                airport.getCity(),
                airport.getCountry(),
                airport.getTimezone(),
                airport.getLatitude(),
                airport.getLongitude(),
                airport.getStatus(),
                terminalCount,
                runwayCount,
                airport.getCreatedAt()
        );
    }

    private TerminalDto toTerminalDto(Terminal terminal) {
        int gateCount = terminal.getGates() != null ? terminal.getGates().size() : 0;
        int counterCount = terminal.getCounters() != null ? terminal.getCounters().size() : 0;

        return new TerminalDto(
                terminal.getId(),
                terminal.getAirport().getId(),
                terminal.getAirport().getIataCode(),
                terminal.getName(),
                terminal.getDescription(),
                gateCount,
                counterCount
        );
    }

    private GateDto toGateDto(Gate gate) {
        return new GateDto(
                gate.getId(),
                gate.getTerminal().getId(),
                gate.getTerminal().getName(),
                gate.getTerminal().getAirport().getId(),
                gate.getTerminal().getAirport().getIataCode(),
                gate.getGateNumber(),
                gate.getStatus()
        );
    }

    private RunwayDto toRunwayDto(Runway runway) {
        List<RunwayDto.MaintenanceWindowDto> windows = runway.getMaintenanceWindows() != null
                ? runway.getMaintenanceWindows().stream()
                .map(w -> new RunwayDto.MaintenanceWindowDto(w.getId(), w.getStartTime().toString(), w.getEndTime().toString(), w.getReason()))
                .toList()
                : List.of();

        return new RunwayDto(
                runway.getId(),
                runway.getAirport().getId(),
                runway.getAirport().getIataCode(),
                runway.getRunwayIdentifier(),
                runway.getLengthMeters(),
                runway.getSurfaceType(),
                runway.getStatus(),
                windows
        );
    }
}
