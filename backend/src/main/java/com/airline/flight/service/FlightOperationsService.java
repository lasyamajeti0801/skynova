package com.airline.flight.service;

import com.airline.common.dto.PageResponse;
import com.airline.flight.dto.CreateFlightRequest;
import com.airline.flight.dto.FlightDelayRequest;
import com.airline.flight.dto.FlightDto;
import com.airline.flight.dto.GateAssignmentRequest;
import com.airline.flight.dto.RunwayAssignmentRequest;
import com.airline.flight.dto.UpdateFlightStatusRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;

public interface FlightOperationsService {

    PageResponse<FlightDto> getAllFlights(Pageable pageable);

    FlightDto getFlightById(Long id);

    FlightDto getFlightByNumberAndDeparture(String flightNumber, Instant departureTime);

    List<FlightDto> searchFlights(String originIata, String destinationIata, Instant startDate, Instant endDate);

    List<FlightDto> getAirportRadarFlights(Long airportId);

    FlightDto scheduleFlight(CreateFlightRequest request);

    FlightDto updateFlightStatus(Long flightId, UpdateFlightStatusRequest request, String changedBy);

    FlightDto recordFlightDelay(Long flightId, FlightDelayRequest request, String changedBy);

    FlightDto assignGate(GateAssignmentRequest request);

    FlightDto assignRunway(RunwayAssignmentRequest request);

    FlightDto cancelFlight(Long flightId, String reason, String changedBy);
}
