package com.airline.maintenance.service;

import com.airline.maintenance.dto.AirworthinessCheckResultDto;
import com.airline.maintenance.dto.CloseMaintenanceLogRequest;
import com.airline.maintenance.dto.CreateMaintenanceLogRequest;
import com.airline.maintenance.dto.MaintenanceLogDto;

import java.util.List;

public interface AircraftMaintenanceService {

    MaintenanceLogDto createLog(CreateMaintenanceLogRequest request);

    MaintenanceLogDto closeLog(String logNumber, CloseMaintenanceLogRequest request);

    MaintenanceLogDto getLogByNumber(String logNumber);

    List<MaintenanceLogDto> getLogsByAircraft(Long aircraftId);

    AirworthinessCheckResultDto checkAircraftAirworthiness(Long aircraftId);
}
