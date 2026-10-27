package com.airline.sustainability.service;

import com.airline.sustainability.dto.CarbonOffsetProjectDto;
import com.airline.sustainability.dto.FlightEmissionsCorsiaRecordDto;
import com.airline.sustainability.dto.RecordFlightEmissionsRequest;
import com.airline.sustainability.dto.SafFuelDepotDto;

import java.util.List;

public interface SustainabilitySafService {

    List<SafFuelDepotDto> getDepotsByAirport(Long airportId);

    FlightEmissionsCorsiaRecordDto recordFlightEmissions(RecordFlightEmissionsRequest request);

    FlightEmissionsCorsiaRecordDto getEmissionsRecordByFlight(Long flightId);

    List<CarbonOffsetProjectDto> getActiveOffsetProjects();
}
