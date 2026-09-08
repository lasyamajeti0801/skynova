package com.airline.airport.service;

import com.airline.airport.dto.AirportDto;
import com.airline.airport.dto.CreateAirportRequest;
import com.airline.airport.dto.CreateGateRequest;
import com.airline.airport.dto.CreateRunwayRequest;
import com.airline.airport.dto.CreateTerminalRequest;
import com.airline.airport.dto.GateDto;
import com.airline.airport.dto.RunwayDto;
import com.airline.airport.dto.RunwayMaintenanceRequest;
import com.airline.airport.dto.TerminalDto;
import com.airline.airport.enums.GateStatus;
import com.airline.common.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface AirportService {

    PageResponse<AirportDto> getAllAirports(Pageable pageable);

    PageResponse<AirportDto> searchAirports(String query, Pageable pageable);

    AirportDto getAirportById(Long id);

    AirportDto getAirportByIata(String iataCode);

    AirportDto createAirport(CreateAirportRequest request);

    AirportDto updateAirport(Long id, CreateAirportRequest request);

    TerminalDto createTerminal(CreateTerminalRequest request);

    List<TerminalDto> getTerminalsByAirport(Long airportId);

    GateDto createGate(CreateGateRequest request);

    List<GateDto> getGatesByTerminal(Long terminalId);

    List<GateDto> getGatesByAirport(Long airportId);

    GateDto updateGateStatus(Long gateId, GateStatus status);

    RunwayDto createRunway(CreateRunwayRequest request);

    List<RunwayDto> getRunwaysByAirport(Long airportId);

    void scheduleRunwayMaintenance(RunwayMaintenanceRequest request);

    boolean isRunwayAvailable(Long runwayId, Instant start, Instant end);
}
