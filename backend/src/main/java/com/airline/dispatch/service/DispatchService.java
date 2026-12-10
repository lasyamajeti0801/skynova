package com.airline.dispatch.service;

import com.airline.dispatch.dto.AviationWeatherReportDto;
import com.airline.dispatch.dto.DispatchBriefingPackageDto;
import com.airline.dispatch.dto.GenerateOfpRequest;
import com.airline.dispatch.dto.NotamAdvisoryDto;
import com.airline.dispatch.dto.OperationalFlightPlanDto;

import java.util.List;

public interface DispatchService {

    OperationalFlightPlanDto generateOfp(GenerateOfpRequest request, String dispatcherName);

    OperationalFlightPlanDto getOfpByFlight(Long flightId);

    OperationalFlightPlanDto signOfpAsCaptain(Long flightId, String captainName);

    DispatchBriefingPackageDto getBriefingPackage(Long flightId);

    AviationWeatherReportDto getLatestWeather(String airportIata);

    List<NotamAdvisoryDto> getNotams(String airportIata);
}
