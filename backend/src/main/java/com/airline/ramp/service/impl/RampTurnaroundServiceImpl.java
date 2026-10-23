package com.airline.ramp.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.ramp.dto.AircraftDeicingLogDto;
import com.airline.ramp.dto.AircraftTurnaroundScheduleDto;
import com.airline.ramp.dto.GroundSupportEquipmentDto;
import com.airline.ramp.dto.RecordDeicingRequest;
import com.airline.ramp.dto.UpdateTurnaroundMilestoneRequest;
import com.airline.ramp.entity.AircraftDeicingLog;
import com.airline.ramp.entity.AircraftTurnaroundSchedule;
import com.airline.ramp.entity.GroundSupportEquipment;
import com.airline.ramp.enums.GseTelematicsStatus;
import com.airline.ramp.enums.TurnaroundMilestoneStatus;
import com.airline.ramp.repository.AircraftDeicingLogRepository;
import com.airline.ramp.repository.AircraftTurnaroundScheduleRepository;
import com.airline.ramp.repository.GroundSupportEquipmentRepository;
import com.airline.ramp.service.RampTurnaroundService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RampTurnaroundServiceImpl implements RampTurnaroundService {

    private final AircraftTurnaroundScheduleRepository turnaroundRepository;
    private final GroundSupportEquipmentRepository gseRepository;
    private final AircraftDeicingLogRepository deicingRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public RampTurnaroundServiceImpl(
            AircraftTurnaroundScheduleRepository turnaroundRepository,
            GroundSupportEquipmentRepository gseRepository,
            AircraftDeicingLogRepository deicingRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.turnaroundRepository = turnaroundRepository;
        this.gseRepository = gseRepository;
        this.deicingRepository = deicingRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public AircraftTurnaroundScheduleDto getOrCreateTurnaround(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        AircraftTurnaroundSchedule turnaround = turnaroundRepository.findByFlightId(flightId)
                .orElseGet(() -> {
                    AircraftTurnaroundSchedule created = new AircraftTurnaroundSchedule(flight, 45);
                    created.setChocksOnTime(Instant.now());
                    return turnaroundRepository.save(created);
                });

        return toDto(turnaround);
    }

    @Override
    @Transactional
    public AircraftTurnaroundScheduleDto updateMilestone(UpdateTurnaroundMilestoneRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        AircraftTurnaroundSchedule turnaround = turnaroundRepository.findByFlightId(request.getFlightId())
                .orElseGet(() -> new AircraftTurnaroundSchedule(flight, 45));

        if (request.getDebarkationStatus() != null) turnaround.setDebarkationStatus(request.getDebarkationStatus());
        if (request.getRefuelingStatus() != null) turnaround.setRefuelingStatus(request.getRefuelingStatus());
        if (request.getCateringStatus() != null) turnaround.setCateringStatus(request.getCateringStatus());
        if (request.getCleaningStatus() != null) turnaround.setCleaningStatus(request.getCleaningStatus());
        if (request.getBaggageCargoStatus() != null) turnaround.setBaggageCargoStatus(request.getBaggageCargoStatus());
        if (request.getBoardingStatus() != null) turnaround.setBoardingStatus(request.getBoardingStatus());
        if (request.getCriticalPathDelayReason() != null) turnaround.setCriticalPathDelayReason(request.getCriticalPathDelayReason());

        boolean allCompleted = turnaround.getDebarkationStatus() == TurnaroundMilestoneStatus.COMPLETED
                && turnaround.getRefuelingStatus() == TurnaroundMilestoneStatus.COMPLETED
                && turnaround.getCateringStatus() == TurnaroundMilestoneStatus.COMPLETED
                && turnaround.getCleaningStatus() == TurnaroundMilestoneStatus.COMPLETED
                && turnaround.getBaggageCargoStatus() == TurnaroundMilestoneStatus.COMPLETED
                && turnaround.getBoardingStatus() == TurnaroundMilestoneStatus.COMPLETED;

        if (allCompleted && turnaround.getChocksOffTime() == null) {
            turnaround.setChocksOffTime(Instant.now());
        }

        AircraftTurnaroundSchedule saved = turnaroundRepository.save(turnaround);

        auditService.logAction(
                "UPDATE_TURNAROUND_PTS",
                "AircraftTurnaroundSchedule",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Updated turnaround PTS milestones for Flight " + flight.getFlightNumber(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroundSupportEquipmentDto> getGseByAirport(Long airportId) {
        return gseRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public GroundSupportEquipmentDto assignGseToGate(String gseCode, String gate) {
        GroundSupportEquipment gse = gseRepository.findByGseCode(gseCode)
                .orElseThrow(() -> new ResourceNotFoundException("GroundSupportEquipment", "gseCode", gseCode));

        gse.setAssignedGate(gate);
        gse.setTelematicsStatus(gate != null ? GseTelematicsStatus.ASSIGNED_TO_GATE : GseTelematicsStatus.AVAILABLE);

        GroundSupportEquipment saved = gseRepository.save(gse);
        return toDto(saved);
    }

    @Override
    @Transactional
    public AircraftDeicingLogDto recordDeicing(RecordDeicingRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        Instant start = Instant.now();
        Instant end = start.plus(12, ChronoUnit.MINUTES);
        Instant expiresAt = end.plus(request.getHoldoverTimeMinutes(), ChronoUnit.MINUTES);

        AircraftDeicingLog log = new AircraftDeicingLog(
                flight,
                request.getDeiceBay(),
                request.getFluidType(),
                request.getFluidMixRatio(),
                start,
                end,
                request.getHoldoverTimeMinutes(),
                expiresAt,
                request.getTechnicianSignature()
        );

        AircraftDeicingLog saved = deicingRepository.save(log);

        auditService.logAction(
                "RECORD_AIRCRAFT_DEICING",
                "AircraftDeicingLog",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Recorded deicing (" + request.getFluidType() + ") for Flight " + flight.getFlightNumber(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AircraftDeicingLogDto> getDeicingLogsByFlight(Long flightId) {
        return deicingRepository.findByFlightId(flightId).stream()
                .map(this::toDto)
                .toList();
    }

    private AircraftTurnaroundScheduleDto toDto(AircraftTurnaroundSchedule s) {
        int count = 0;
        if (s.getDebarkationStatus() == TurnaroundMilestoneStatus.COMPLETED) count++;
        if (s.getRefuelingStatus() == TurnaroundMilestoneStatus.COMPLETED) count++;
        if (s.getCateringStatus() == TurnaroundMilestoneStatus.COMPLETED) count++;
        if (s.getCleaningStatus() == TurnaroundMilestoneStatus.COMPLETED) count++;
        if (s.getBaggageCargoStatus() == TurnaroundMilestoneStatus.COMPLETED) count++;
        if (s.getBoardingStatus() == TurnaroundMilestoneStatus.COMPLETED) count++;

        int percentage = (count * 100) / 6;

        String originIata = s.getFlight().getRoute() != null && s.getFlight().getRoute().getOriginAirport() != null
                ? s.getFlight().getRoute().getOriginAirport().getIataCode() : "JFK";
        String destIata = s.getFlight().getRoute() != null && s.getFlight().getRoute().getDestinationAirport() != null
                ? s.getFlight().getRoute().getDestinationAirport().getIataCode() : "LHR";

        return new AircraftTurnaroundScheduleDto(
                s.getId(),
                s.getFlight().getId(),
                s.getFlight().getFlightNumber(),
                originIata,
                destIata,
                s.getTurnaroundTargetMinutes(),
                s.getChocksOnTime(),
                s.getChocksOffTime(),
                s.getDebarkationStatus(),
                s.getRefuelingStatus(),
                s.getCateringStatus(),
                s.getCleaningStatus(),
                s.getBaggageCargoStatus(),
                s.getBoardingStatus(),
                s.getCriticalPathDelayReason(),
                percentage
        );
    }

    private GroundSupportEquipmentDto toDto(GroundSupportEquipment g) {
        return new GroundSupportEquipmentDto(
                g.getId(),
                g.getAirport().getId(),
                g.getAirport().getIataCode(),
                g.getGseCode(),
                g.getEquipmentType(),
                g.getEquipmentType().getDescription(),
                g.getFuelBatteryPercent(),
                g.getTelematicsStatus(),
                g.getAssignedGate()
        );
    }

    private AircraftDeicingLogDto toDto(AircraftDeicingLog l) {
        boolean active = Instant.now().isBefore(l.getHoldoverExpiresAt());
        return new AircraftDeicingLogDto(
                l.getId(),
                l.getFlight().getId(),
                l.getFlight().getFlightNumber(),
                l.getDeiceBay(),
                l.getFluidType(),
                l.getFluidType().getDescription(),
                l.getFluidMixRatio(),
                l.getApplicationStartTime(),
                l.getApplicationEndTime(),
                l.getHoldoverTimeMinutes(),
                l.getHoldoverExpiresAt(),
                active,
                l.getTechnicianSignature()
        );
    }
}
