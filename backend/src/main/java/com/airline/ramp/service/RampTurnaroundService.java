package com.airline.ramp.service;

import com.airline.ramp.dto.AircraftDeicingLogDto;
import com.airline.ramp.dto.AircraftTurnaroundScheduleDto;
import com.airline.ramp.dto.GroundSupportEquipmentDto;
import com.airline.ramp.dto.RecordDeicingRequest;
import com.airline.ramp.dto.UpdateTurnaroundMilestoneRequest;

import java.util.List;

public interface RampTurnaroundService {

    AircraftTurnaroundScheduleDto getOrCreateTurnaround(Long flightId);

    AircraftTurnaroundScheduleDto updateMilestone(UpdateTurnaroundMilestoneRequest request);

    List<GroundSupportEquipmentDto> getGseByAirport(Long airportId);

    GroundSupportEquipmentDto assignGseToGate(String gseCode, String gate);

    AircraftDeicingLogDto recordDeicing(RecordDeicingRequest request);

    List<AircraftDeicingLogDto> getDeicingLogsByFlight(Long flightId);
}
