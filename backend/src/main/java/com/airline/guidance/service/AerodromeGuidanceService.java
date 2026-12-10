package com.airline.guidance.service;

import com.airline.guidance.dto.AerodromeSurfaceNodeDto;
import com.airline.guidance.dto.AerodromeTaxiClearanceDto;
import com.airline.guidance.dto.IssueTaxiClearanceRequest;
import com.airline.guidance.enums.TaxiClearanceStatus;

import java.util.List;

public interface AerodromeGuidanceService {

    List<AerodromeSurfaceNodeDto> getSurfaceNodesByAirport(Long airportId);

    AerodromeSurfaceNodeDto toggleStopBar(Long nodeId, boolean illuminate);

    AerodromeTaxiClearanceDto issueTaxiClearance(IssueTaxiClearanceRequest request);

    AerodromeTaxiClearanceDto updateClearanceStatus(String clearanceCode, TaxiClearanceStatus status);

    List<AerodromeTaxiClearanceDto> getClearancesByFlight(Long flightId);
}
