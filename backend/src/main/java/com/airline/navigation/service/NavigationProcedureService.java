package com.airline.navigation.service;

import com.airline.navigation.dto.CreateNavigationProcedureRequest;
import com.airline.navigation.dto.NavigationProcedureDto;
import com.airline.navigation.enums.NavigationProcedureType;

import java.util.List;

public interface NavigationProcedureService {

    List<NavigationProcedureDto> getProceduresByAirport(Long airportId);

    List<NavigationProcedureDto> getProceduresByAirportAndType(Long airportId, NavigationProcedureType type);

    NavigationProcedureDto getProcedureById(Long procedureId);

    NavigationProcedureDto createProcedure(CreateNavigationProcedureRequest request);
}
