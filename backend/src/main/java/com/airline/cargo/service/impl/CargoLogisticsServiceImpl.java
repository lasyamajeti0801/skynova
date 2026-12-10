package com.airline.cargo.service.impl;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.cargo.dto.AirWaybillDto;
import com.airline.cargo.dto.AssignCargoToUldRequest;
import com.airline.cargo.dto.CargoUldManifestItemDto;
import com.airline.cargo.dto.CreateAirWaybillRequest;
import com.airline.cargo.dto.UnitLoadDeviceDto;
import com.airline.cargo.entity.AirWaybill;
import com.airline.cargo.entity.CargoUldManifestItem;
import com.airline.cargo.entity.UnitLoadDevice;
import com.airline.cargo.enums.AwbStatus;
import com.airline.cargo.enums.UldServiceability;
import com.airline.cargo.repository.AirWaybillRepository;
import com.airline.cargo.repository.CargoUldManifestItemRepository;
import com.airline.cargo.repository.UnitLoadDeviceRepository;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.cargo.service.CargoLogisticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Service
public class CargoLogisticsServiceImpl implements CargoLogisticsService {

    private final AirWaybillRepository awbRepository;
    private final UnitLoadDeviceRepository uldRepository;
    private final CargoUldManifestItemRepository manifestRepository;
    private final AirportRepository airportRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public CargoLogisticsServiceImpl(
            AirWaybillRepository awbRepository,
            UnitLoadDeviceRepository uldRepository,
            CargoUldManifestItemRepository manifestRepository,
            AirportRepository airportRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.awbRepository = awbRepository;
        this.uldRepository = uldRepository;
        this.manifestRepository = manifestRepository;
        this.airportRepository = airportRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public AirWaybillDto bookAirWaybill(CreateAirWaybillRequest request) {
        Airport origin = airportRepository.findById(request.getOriginAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getOriginAirportId()));

        Airport destination = airportRepository.findById(request.getDestinationAirportId())
                .orElseThrow(() -> new ResourceNotFoundException("Airport", "id", request.getDestinationAirportId()));

        Flight flight = null;
        if (request.getFlightId() != null) {
            flight = flightRepository.findById(request.getFlightId())
                    .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));
        }

        // Generate 11-digit IATA AWB Number: e.g. 176-12345675
        String randomSuffix = String.format("%08d", new Random().nextInt(100_000_000));
        String awbNumber = "176-" + randomSuffix;

        AirWaybill awb = new AirWaybill(
                awbNumber,
                flight,
                origin,
                destination,
                request.getShipperName(),
                request.getConsigneeName(),
                request.getPiecesCount(),
                request.getGrossWeightKg(),
                request.getChargeableWeightKg(),
                request.getDeclaredValueCustoms(),
                request.getNatureOfGoods(),
                request.getSpecialHandlingCode(),
                AwbStatus.BOOKED
        );

        AirWaybill saved = awbRepository.save(awb);

        auditService.logAction(
                "BOOK_AIR_WAYBILL",
                "AirWaybill",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Booked AWB " + awbNumber + " (" + request.getNatureOfGoods() + ", " + request.getGrossWeightKg() + "kg)",
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AirWaybillDto getAwbByNumber(String awbNumber) {
        AirWaybill awb = awbRepository.findByAwbNumber(awbNumber)
                .orElseThrow(() -> new ResourceNotFoundException("AirWaybill", "awbNumber", awbNumber));
        return toDto(awb);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AirWaybillDto> getAwbsByFlight(Long flightId) {
        return awbRepository.findByFlightId(flightId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnitLoadDeviceDto> getUldsByAirport(Long airportId) {
        return uldRepository.findByCurrentAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CargoUldManifestItemDto loadAwbIntoUld(AssignCargoToUldRequest request) {
        UnitLoadDevice uld = uldRepository.findById(request.getUldId())
                .orElseThrow(() -> new ResourceNotFoundException("UnitLoadDevice", "id", request.getUldId()));

        if (uld.getServiceabilityStatus() != UldServiceability.SERVICEABLE) {
            throw new BusinessRuleException("ULD " + uld.getUldCode() + " is currently unserviceable (" + uld.getServiceabilityStatus() + ")");
        }

        AirWaybill awb = awbRepository.findById(request.getAwbId())
                .orElseThrow(() -> new ResourceNotFoundException("AirWaybill", "id", request.getAwbId()));

        // Calculate current weight of ULD
        List<CargoUldManifestItem> existingItems = manifestRepository.findByUldId(uld.getId());
        BigDecimal currentWeight = existingItems.stream()
                .map(CargoUldManifestItem::getLoadedWeightKg)
                .reduce(uld.getTareWeightKg(), BigDecimal::add);

        BigDecimal projectedWeight = currentWeight.add(request.getLoadedWeightKg());
        if (projectedWeight.compareTo(uld.getMaxGrossWeightKg()) > 0) {
            throw new BusinessRuleException("Loading this cargo would exceed ULD max gross weight limit of " + uld.getMaxGrossWeightKg() + " kg");
        }

        CargoUldManifestItem item = new CargoUldManifestItem(
                uld,
                awb,
                request.getLoadedPieces(),
                request.getLoadedWeightKg(),
                request.getCompartmentPosition() != null ? request.getCompartmentPosition() : "FWD"
        );

        CargoUldManifestItem saved = manifestRepository.save(item);

        awb.setAwbStatus(AwbStatus.LOADED);
        awbRepository.save(awb);

        auditService.logAction(
                "LOAD_CARGO_TO_ULD",
                "CargoUldManifestItem",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Loaded AWB " + awb.getAwbNumber() + " into ULD " + uld.getUldCode(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CargoUldManifestItemDto> getUldManifest(Long uldId) {
        return manifestRepository.findByUldId(uldId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public AirWaybillDto updateAwbStatus(Long awbId, AwbStatus newStatus) {
        AirWaybill awb = awbRepository.findById(awbId)
                .orElseThrow(() -> new ResourceNotFoundException("AirWaybill", "id", awbId));

        awb.setAwbStatus(newStatus);
        AirWaybill saved = awbRepository.save(awb);

        auditService.logAction(
                "UPDATE_AWB_STATUS",
                "AirWaybill",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Updated AWB " + awb.getAwbNumber() + " status to " + newStatus,
                null,
                null
        );

        return toDto(saved);
    }

    private AirWaybillDto toDto(AirWaybill a) {
        return new AirWaybillDto(
                a.getId(),
                a.getAwbNumber(),
                a.getFlight() != null ? a.getFlight().getId() : null,
                a.getFlight() != null ? a.getFlight().getFlightNumber() : null,
                a.getOriginAirport().getId(),
                a.getOriginAirport().getIataCode(),
                a.getDestinationAirport().getId(),
                a.getDestinationAirport().getIataCode(),
                a.getShipperName(),
                a.getConsigneeName(),
                a.getPiecesCount(),
                a.getGrossWeightKg(),
                a.getChargeableWeightKg(),
                a.getDeclaredValueCustoms(),
                a.getNatureOfGoods(),
                a.getSpecialHandlingCode(),
                a.getSpecialHandlingCode() != null ? a.getSpecialHandlingCode().getDescription() : null,
                a.getAwbStatus(),
                a.getCreatedAt()
        );
    }

    private UnitLoadDeviceDto toDto(UnitLoadDevice u) {
        return new UnitLoadDeviceDto(
                u.getId(),
                u.getUldCode(),
                u.getUldType(),
                u.getUldType().getDescription(),
                u.getOwnerAirline().getId(),
                u.getOwnerAirline().getIataCode(),
                u.getTareWeightKg(),
                u.getMaxGrossWeightKg(),
                u.getCurrentAirport().getId(),
                u.getCurrentAirport().getIataCode(),
                u.getCurrentLocationRef(),
                u.getServiceabilityStatus()
        );
    }

    private CargoUldManifestItemDto toDto(CargoUldManifestItem m) {
        return new CargoUldManifestItemDto(
                m.getId(),
                m.getUld().getId(),
                m.getUld().getUldCode(),
                m.getAwb().getId(),
                m.getAwb().getAwbNumber(),
                m.getAwb().getShipperName(),
                m.getAwb().getConsigneeName(),
                m.getLoadedPieces(),
                m.getLoadedWeightKg(),
                m.getCompartmentPosition()
        );
    }
}
