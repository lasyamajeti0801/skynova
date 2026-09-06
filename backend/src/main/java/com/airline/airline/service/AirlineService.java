package com.airline.airline.service;

import com.airline.airline.dto.AirlineBranchDto;
import com.airline.airline.dto.AirlineDto;
import com.airline.airline.dto.CreateAirlineRequest;
import com.airline.common.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AirlineService {

    PageResponse<AirlineDto> getAllAirlines(Pageable pageable);

    PageResponse<AirlineDto> searchAirlines(String query, Pageable pageable);

    AirlineDto getAirlineById(Long id);

    AirlineDto getAirlineByIata(String iataCode);

    AirlineDto createAirline(CreateAirlineRequest request);

    AirlineDto updateAirline(Long id, CreateAirlineRequest request);

    AirlineBranchDto createBranch(Long airlineId, Long airportId, String phone, String email, String manager);

    List<AirlineBranchDto> getBranchesByAirline(Long airlineId);
}
