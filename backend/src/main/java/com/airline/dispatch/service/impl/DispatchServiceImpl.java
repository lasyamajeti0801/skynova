package com.airline.dispatch.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.dispatch.dto.AviationWeatherReportDto;
import com.airline.dispatch.dto.DispatchBriefingPackageDto;
import com.airline.dispatch.dto.FlightWaypointDto;
import com.airline.dispatch.dto.GenerateOfpRequest;
import com.airline.dispatch.dto.NotamAdvisoryDto;
import com.airline.dispatch.dto.OperationalFlightPlanDto;
import com.airline.dispatch.entity.AviationWeatherReport;
import com.airline.dispatch.entity.FlightWaypoint;
import com.airline.dispatch.entity.NotamAdvisory;
import com.airline.dispatch.entity.OperationalFlightPlan;
import com.airline.dispatch.enums.DispatchStatus;
import com.airline.dispatch.repository.AviationWeatherReportRepository;
import com.airline.dispatch.repository.FlightWaypointRepository;
import com.airline.dispatch.repository.NotamAdvisoryRepository;
import com.airline.dispatch.repository.OperationalFlightPlanRepository;
import com.airline.dispatch.service.DispatchService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DispatchServiceImpl implements DispatchService {

    private final OperationalFlightPlanRepository ofpRepository;
    private final FlightWaypointRepository waypointRepository;
    private final AviationWeatherReportRepository weatherRepository;
    private final NotamAdvisoryRepository notamRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public DispatchServiceImpl(
            OperationalFlightPlanRepository ofpRepository,
            FlightWaypointRepository waypointRepository,
            AviationWeatherReportRepository weatherRepository,
            NotamAdvisoryRepository notamRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.ofpRepository = ofpRepository;
        this.waypointRepository = waypointRepository;
        this.weatherRepository = weatherRepository;
        this.notamRepository = notamRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public OperationalFlightPlanDto generateOfp(GenerateOfpRequest request, String dispatcherName) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        BigDecimal tripFuel = request.getTripFuelKg();
        // 5% contingency fuel, min 450 kg
        BigDecimal contingencyFuel = tripFuel.multiply(new BigDecimal("0.05")).max(new BigDecimal("450.00")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal alternateFuel = new BigDecimal("1400.00");
        BigDecimal finalReserveFuel = new BigDecimal("1250.00");
        BigDecimal extraHolding = request.getExtraHoldingFuelKg() != null ? request.getExtraHoldingFuelKg() : BigDecimal.ZERO;
        BigDecimal blockFuel = tripFuel.add(contingencyFuel).add(alternateFuel).add(finalReserveFuel).add(extraHolding);

        String ofpNumber = "OFP-" + flight.getFlightNumber() + "-" + LocalDate.now().toString().replace("-", "");

        OperationalFlightPlan ofp = new OperationalFlightPlan(
                flight,
                ofpNumber,
                request.getPlannedFlightLevel(),
                request.getCostIndex(),
                tripFuel,
                contingencyFuel,
                alternateFuel,
                finalReserveFuel,
                extraHolding,
                blockFuel,
                request.getAlternateAirportIata(),
                request.getEtopsRuleMinutes(),
                dispatcherName != null ? dispatcherName : "Senior Dispatch Officer"
        );

        OperationalFlightPlan saved = ofpRepository.save(ofp);

        // Add standard navigation route waypoints
        List<FlightWaypoint> waypoints = new ArrayList<>();
        waypoints.add(new FlightWaypoint(saved, 1, "MERIT", "J42", new BigDecimal("41.25"), new BigDecimal("-73.20"), request.getPlannedFlightLevel(), 12, -49));
        waypoints.add(new FlightWaypoint(saved, 2, "HFD", "Q480", new BigDecimal("41.77"), new BigDecimal("-72.68"), request.getPlannedFlightLevel(), 15, -50));
        waypoints.add(new FlightWaypoint(saved, 3, "PUT", "DIRECT", new BigDecimal("41.95"), new BigDecimal("-71.85"), request.getPlannedFlightLevel(), 8, -48));
        waypointRepository.saveAll(waypoints);
        saved.setWaypoints(waypoints);

        auditService.logAction(
                "GENERATE_OFP",
                "OperationalFlightPlan",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Generated " + ofpNumber + " for flight " + flight.getFlightNumber() + " with " + blockFuel + "kg block fuel",
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OperationalFlightPlanDto getOfpByFlight(Long flightId) {
        OperationalFlightPlan ofp = ofpRepository.findByFlightId(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("OperationalFlightPlan", "flightId", flightId));
        return toDto(ofp);
    }

    @Override
    @Transactional
    public OperationalFlightPlanDto signOfpAsCaptain(Long flightId, String captainName) {
        OperationalFlightPlan ofp = ofpRepository.findByFlightId(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("OperationalFlightPlan", "flightId", flightId));

        ofp.setDispatchStatus(DispatchStatus.ACCEPTED_BY_CAPTAIN);
        ofp.setCaptainSignature(captainName != null ? captainName : "Capt. Pilot-in-Command");

        OperationalFlightPlan saved = ofpRepository.save(ofp);

        auditService.logAction(
                "SIGN_OFP",
                "OperationalFlightPlan",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "OFP signed and accepted by " + ofp.getCaptainSignature(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DispatchBriefingPackageDto getBriefingPackage(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        OperationalFlightPlan ofp = ofpRepository.findByFlightId(flightId).orElse(null);
        OperationalFlightPlanDto ofpDto = ofp != null ? toDto(ofp) : null;

        String originIata = flight.getRoute().getOriginAirport().getIataCode();
        String destIata = flight.getRoute().getDestinationAirport().getIataCode();
        String altIata = ofp != null ? ofp.getAlternateAirportIata() : "BOS";

        AviationWeatherReportDto originWx = getLatestWeather(originIata);
        AviationWeatherReportDto destWx = getLatestWeather(destIata);
        AviationWeatherReportDto altWx = getLatestWeather(altIata);

        List<NotamAdvisoryDto> notams = notamRepository.findByAirportIataOrderByEffectiveFromDesc(originIata).stream()
                .map(this::toDto)
                .toList();

        return new DispatchBriefingPackageDto(ofpDto, originWx, destWx, altWx, notams);
    }

    @Override
    @Transactional(readOnly = true)
    public AviationWeatherReportDto getLatestWeather(String airportIata) {
        return weatherRepository.findFirstByAirportIataOrderByObservationTimeDesc(airportIata)
                .map(this::toDto)
                .orElseGet(() -> {
                    AviationWeatherReport fallback = new AviationWeatherReport(
                            airportIata, "METAR", airportIata + " 031200Z 27010KT 9999 FEW035 20/12 Q1015 NOSIG",
                            com.airline.dispatch.enums.FlightCategory.VFR, 270, 10, null,
                            new BigDecimal("10.0"), new BigDecimal("1015.0"), 20, 12, Instant.now());
                    return toDto(fallback);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotamAdvisoryDto> getNotams(String airportIata) {
        return notamRepository.findByAirportIataOrderByEffectiveFromDesc(airportIata).stream()
                .map(this::toDto)
                .toList();
    }

    private OperationalFlightPlanDto toDto(OperationalFlightPlan ofp) {
        List<FlightWaypointDto> wpDtos = ofp.getWaypoints() != null
                ? ofp.getWaypoints().stream().map(this::toDto).toList()
                : List.of();

        return new OperationalFlightPlanDto(
                ofp.getId(),
                ofp.getFlight().getId(),
                ofp.getFlight().getFlightNumber(),
                ofp.getFlight().getRoute().getOriginAirport().getIataCode(),
                ofp.getFlight().getRoute().getDestinationAirport().getIataCode(),
                ofp.getOfpNumber(),
                ofp.getPlannedFlightLevel(),
                ofp.getCostIndex(),
                ofp.getTripFuelKg(),
                ofp.getContingencyFuelKg(),
                ofp.getAlternateFuelKg(),
                ofp.getFinalReserveFuelKg(),
                ofp.getExtraHoldingFuelKg(),
                ofp.getBlockFuelKg(),
                ofp.getAlternateAirportIata(),
                ofp.getEtopsRuleMinutes(),
                ofp.getDispatcherName(),
                ofp.getDispatchStatus(),
                ofp.getCaptainSignature(),
                wpDtos
        );
    }

    private FlightWaypointDto toDto(FlightWaypoint wp) {
        return new FlightWaypointDto(
                wp.getId(),
                wp.getSequenceOrder(),
                wp.getWaypointIdent(),
                wp.getAirway(),
                wp.getLatitude(),
                wp.getLongitude(),
                wp.getFlightLevel(),
                wp.getWindComponentKts(),
                wp.getTemperatureCelsius()
        );
    }

    private AviationWeatherReportDto toDto(AviationWeatherReport wx) {
        return new AviationWeatherReportDto(
                wx.getId(),
                wx.getAirportIata(),
                wx.getReportType(),
                wx.getRawText(),
                wx.getFlightCategory(),
                wx.getFlightCategory().getDescription(),
                wx.getWindDirectionDegrees(),
                wx.getWindSpeedKnots(),
                wx.getWindGustKnots(),
                wx.getVisibilityStatuteMiles(),
                wx.getAltimeterHpa(),
                wx.getTemperatureC(),
                wx.getDewpointC(),
                wx.getObservationTime()
        );
    }

    private NotamAdvisoryDto toDto(NotamAdvisory n) {
        return new NotamAdvisoryDto(
                n.getId(),
                n.getNotamKey(),
                n.getAirportIata(),
                n.getQCode(),
                n.getSubject(),
                n.getDescription(),
                n.getEffectiveFrom(),
                n.getEffectiveTo(),
                n.getSeverity()
        );
    }
}
