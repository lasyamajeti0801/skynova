package com.airline.engineering.service;

import com.airline.engineering.dto.AircraftRotablePartDto;
import com.airline.engineering.dto.AircraftTechLogEntryDto;
import com.airline.engineering.dto.CreateTechLogEntryRequest;

import java.util.List;

public interface AircraftEngineeringService {

    AircraftTechLogEntryDto createTechLogEntry(CreateTechLogEntryRequest request);

    List<AircraftTechLogEntryDto> getTechLogByAircraft(Long aircraftId);

    List<AircraftTechLogEntryDto> getOpenDeferrals();

    AircraftTechLogEntryDto closeDeferral(String logNumber, String correctiveAction, String engineerLicense);

    List<AircraftRotablePartDto> getPartsByAircraft(Long aircraftId);

    List<AircraftRotablePartDto> getUnserviceableParts();
}
