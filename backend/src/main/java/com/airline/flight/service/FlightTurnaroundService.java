package com.airline.flight.service;

import com.airline.flight.dto.FlightTurnaroundDto;
import com.airline.flight.dto.UpdateTurnaroundRequest;

public interface FlightTurnaroundService {

    FlightTurnaroundDto getTurnaroundByFlight(Long flightId);

    FlightTurnaroundDto updateMilestones(Long flightId, UpdateTurnaroundRequest request);
}
