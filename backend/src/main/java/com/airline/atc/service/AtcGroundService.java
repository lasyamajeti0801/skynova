package com.airline.atc.service;

import com.airline.atc.dto.AcdmMilestoneDto;
import com.airline.atc.dto.AirportSlotAllocationDto;
import com.airline.atc.dto.AirportTaxiwayNodeDto;
import com.airline.atc.dto.ApronMovementClearanceDto;
import com.airline.atc.dto.GroundMovementRadarDto;
import com.airline.atc.dto.IssueClearanceRequest;
import com.airline.atc.dto.UpdateAcdmRequest;

import java.util.List;

public interface AtcGroundService {

    GroundMovementRadarDto getGroundRadar(Long airportId);

    List<AirportTaxiwayNodeDto> getTaxiwayNodes(Long airportId);

    ApronMovementClearanceDto issueClearance(IssueClearanceRequest request, String controllerName);

    List<ApronMovementClearanceDto> getClearancesForFlight(Long flightId);

    AcdmMilestoneDto getOrCreateAcdmMilestone(Long flightId);

    AcdmMilestoneDto updateAcdmMilestones(Long flightId, UpdateAcdmRequest request);

    List<AirportSlotAllocationDto> getSlots(Long airportId, String season);
}
