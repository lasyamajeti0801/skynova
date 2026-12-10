package com.airline.aircraft.service;

import com.airline.aircraft.dto.AircraftDto;
import com.airline.aircraft.dto.AircraftModelDto;
import com.airline.aircraft.dto.CreateAircraftModelRequest;
import com.airline.aircraft.dto.CreateAircraftRequest;
import com.airline.aircraft.dto.SeatDto;
import com.airline.aircraft.dto.SeatLayoutGenerationRequest;
import com.airline.aircraft.enums.AircraftStatus;
import com.airline.common.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AircraftService {

    PageResponse<AircraftDto> getAllAircraft(Pageable pageable);

    List<AircraftDto> getAircraftByAirline(Long airlineId);

    AircraftDto getAircraftById(Long id);

    AircraftDto getAircraftByRegistration(String registrationNumber);

    AircraftDto createAircraft(CreateAircraftRequest request);

    AircraftDto updateAircraftStatus(Long id, AircraftStatus status);

    AircraftModelDto createModel(CreateAircraftModelRequest request);

    List<AircraftModelDto> getAllModels();

    List<SeatDto> getSeatsByAircraft(Long aircraftId);

    List<SeatDto> generateSeatLayout(SeatLayoutGenerationRequest request);

    boolean isAircraftAvailableForFlight(Long aircraftId);
}
