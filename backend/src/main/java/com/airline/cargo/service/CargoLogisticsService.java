package com.airline.cargo.service;

import com.airline.cargo.dto.AirWaybillDto;
import com.airline.cargo.dto.AssignCargoToUldRequest;
import com.airline.cargo.dto.CargoUldManifestItemDto;
import com.airline.cargo.dto.CreateAirWaybillRequest;
import com.airline.cargo.dto.UnitLoadDeviceDto;
import com.airline.cargo.enums.AwbStatus;

import java.util.List;

public interface CargoLogisticsService {

    AirWaybillDto bookAirWaybill(CreateAirWaybillRequest request);

    AirWaybillDto getAwbByNumber(String awbNumber);

    List<AirWaybillDto> getAwbsByFlight(Long flightId);

    List<UnitLoadDeviceDto> getUldsByAirport(Long airportId);

    CargoUldManifestItemDto loadAwbIntoUld(AssignCargoToUldRequest request);

    List<CargoUldManifestItemDto> getUldManifest(Long uldId);

    AirWaybillDto updateAwbStatus(Long awbId, AwbStatus newStatus);
}
