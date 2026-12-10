package com.airline.sustainability.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.sustainability.dto.CarbonOffsetProjectDto;
import com.airline.sustainability.dto.FlightEmissionsCorsiaRecordDto;
import com.airline.sustainability.dto.RecordFlightEmissionsRequest;
import com.airline.sustainability.dto.SafFuelDepotDto;
import com.airline.sustainability.entity.CarbonOffsetProject;
import com.airline.sustainability.entity.FlightEmissionsCorsiaRecord;
import com.airline.sustainability.entity.SafFuelDepot;
import com.airline.sustainability.enums.CorsiaComplianceStatus;
import com.airline.sustainability.repository.CarbonOffsetProjectRepository;
import com.airline.sustainability.repository.FlightEmissionsCorsiaRecordRepository;
import com.airline.sustainability.repository.SafFuelDepotRepository;
import com.airline.sustainability.service.SustainabilitySafService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Service
public class SustainabilitySafServiceImpl implements SustainabilitySafService {

    private static final BigDecimal JET_A1_EMISSION_FACTOR = new BigDecimal("3.16"); // 3.16 kg CO2 per kg Jet A1
    private static final BigDecimal SAF_REDUCTION_FACTOR = new BigDecimal("0.20"); // 80% lifecycle CO2 reduction

    private final SafFuelDepotRepository depotRepository;
    private final FlightEmissionsCorsiaRecordRepository emissionsRepository;
    private final CarbonOffsetProjectRepository offsetRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public SustainabilitySafServiceImpl(
            SafFuelDepotRepository depotRepository,
            FlightEmissionsCorsiaRecordRepository emissionsRepository,
            CarbonOffsetProjectRepository offsetRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.depotRepository = depotRepository;
        this.emissionsRepository = emissionsRepository;
        this.offsetRepository = offsetRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SafFuelDepotDto> getDepotsByAirport(Long airportId) {
        return depotRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public FlightEmissionsCorsiaRecordDto recordFlightEmissions(RecordFlightEmissionsRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        BigDecimal totalBurnedKg = request.getFuelBurnedKg();
        BigDecimal rawSafKg = request.getSafFuelUsedKg() != null ? request.getSafFuelUsedKg() : BigDecimal.ZERO;
        final BigDecimal safKg = rawSafKg.compareTo(totalBurnedKg) > 0 ? totalBurnedKg : rawSafKg;
        BigDecimal fossilKg = totalBurnedKg.subtract(safKg);

        // Gross CO2 (all fossil baseline) in metric tons
        BigDecimal grossCo2Tons = totalBurnedKg.multiply(JET_A1_EMISSION_FACTOR)
                .divide(new BigDecimal("1000"), 3, RoundingMode.HALF_UP);

        // Net CO2 considering SAF lifecycle reduction
        BigDecimal fossilCo2Kg = fossilKg.multiply(JET_A1_EMISSION_FACTOR);
        BigDecimal safCo2Kg = safKg.multiply(JET_A1_EMISSION_FACTOR).multiply(SAF_REDUCTION_FACTOR);
        BigDecimal netCo2Tons = fossilCo2Kg.add(safCo2Kg)
                .divide(new BigDecimal("1000"), 3, RoundingMode.HALF_UP);

        FlightEmissionsCorsiaRecord record = emissionsRepository.findByFlightId(flight.getId())
                .orElseGet(() -> new FlightEmissionsCorsiaRecord(flight, totalBurnedKg, safKg, grossCo2Tons, netCo2Tons, CorsiaComplianceStatus.COMPLIANT, Instant.now()));

        record.setFuelBurnedKg(totalBurnedKg);
        record.setSafFuelUsedKg(safKg);
        record.setGrossCo2MetricTons(grossCo2Tons);
        record.setNetCo2MetricTons(netCo2Tons);
        record.setCorsiaComplianceStatus(CorsiaComplianceStatus.COMPLIANT);
        record.setVerifiedAt(Instant.now());

        FlightEmissionsCorsiaRecord saved = emissionsRepository.save(record);

        auditService.logAction(
                "RECORD_FLIGHT_EMISSIONS",
                "FlightEmissionsCorsiaRecord",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Logged emissions for Flight " + flight.getFlightNumber() + " (Gross: " + grossCo2Tons + "T, Net: " + netCo2Tons + "T)",
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FlightEmissionsCorsiaRecordDto getEmissionsRecordByFlight(Long flightId) {
        FlightEmissionsCorsiaRecord record = emissionsRepository.findByFlightId(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("FlightEmissionsCorsiaRecord", "flightId", flightId));
        return toDto(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarbonOffsetProjectDto> getActiveOffsetProjects() {
        return offsetRepository.findByIsActiveTrue().stream()
                .map(this::toDto)
                .toList();
    }

    private SafFuelDepotDto toDto(SafFuelDepot d) {
        int fill = d.getCapacityLiters().compareTo(BigDecimal.ZERO) > 0
                ? d.getCurrentVolumeLiters().divide(d.getCapacityLiters(), 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100")).intValue()
                : 0;

        return new SafFuelDepotDto(
                d.getId(),
                d.getAirport().getId(),
                d.getAirport().getIataCode(),
                d.getDepotName(),
                d.getSafBlendRatioPercent(),
                d.getCurrentVolumeLiters(),
                d.getCapacityLiters(),
                d.getPricePremiumPerLiter(),
                fill
        );
    }

    private FlightEmissionsCorsiaRecordDto toDto(FlightEmissionsCorsiaRecord r) {
        BigDecimal safPct = r.getFuelBurnedKg().compareTo(BigDecimal.ZERO) > 0
                ? r.getSafFuelUsedKg().divide(r.getFuelBurnedKg(), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal savedTons = r.getGrossCo2MetricTons().subtract(r.getNetCo2MetricTons());

        String originIata = r.getFlight().getRoute() != null && r.getFlight().getRoute().getOriginAirport() != null
                ? r.getFlight().getRoute().getOriginAirport().getIataCode() : "JFK";
        String destIata = r.getFlight().getRoute() != null && r.getFlight().getRoute().getDestinationAirport() != null
                ? r.getFlight().getRoute().getDestinationAirport().getIataCode() : "LHR";

        return new FlightEmissionsCorsiaRecordDto(
                r.getId(),
                r.getFlight().getId(),
                r.getFlight().getFlightNumber(),
                originIata,
                destIata,
                r.getFuelBurnedKg(),
                r.getSafFuelUsedKg(),
                safPct,
                r.getGrossCo2MetricTons(),
                r.getNetCo2MetricTons(),
                savedTons,
                r.getCorsiaComplianceStatus(),
                r.getVerifiedAt()
        );
    }

    private CarbonOffsetProjectDto toDto(CarbonOffsetProject p) {
        return new CarbonOffsetProjectDto(
                p.getId(),
                p.getProjectName(),
                p.getProjectType(),
                p.getProjectType().getDescription(),
                p.getCertificationStandard(),
                p.getCostPerMetricTon(),
                p.isActive()
        );
    }
}
