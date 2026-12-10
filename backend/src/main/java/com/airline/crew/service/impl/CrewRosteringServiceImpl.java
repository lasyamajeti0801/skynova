package com.airline.crew.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.crew.dto.AssignCrewRequest;
import com.airline.crew.dto.CreateCrewMemberRequest;
import com.airline.crew.dto.CrewMemberDto;
import com.airline.crew.dto.FtlComplianceResultDto;
import com.airline.crew.dto.RosterAssignmentDto;
import com.airline.crew.entity.CrewMember;
import com.airline.crew.entity.CrewRosterAssignment;
import com.airline.crew.repository.CrewMemberRepository;
import com.airline.crew.repository.CrewRosterAssignmentRepository;
import com.airline.crew.service.CrewRosteringService;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class CrewRosteringServiceImpl implements CrewRosteringService {

    private final CrewMemberRepository crewRepository;
    private final CrewRosterAssignmentRepository rosterRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public CrewRosteringServiceImpl(
            CrewMemberRepository crewRepository,
            CrewRosterAssignmentRepository rosterRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.crewRepository = crewRepository;
        this.rosterRepository = rosterRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public CrewMemberDto createCrewMember(CreateCrewMemberRequest request) {
        if (crewRepository.findByEmployeeId(request.getEmployeeId().trim()).isPresent()) {
            throw new ConflictException("Crew member with employee ID " + request.getEmployeeId() + " already exists");
        }
        if (crewRepository.findByEmail(request.getEmail().trim()).isPresent()) {
            throw new ConflictException("Crew member with email " + request.getEmail() + " already exists");
        }

        CrewMember crew = new CrewMember(
                request.getEmployeeId().trim(),
                request.getFirstName().trim(),
                request.getLastName().trim(),
                request.getEmail().trim(),
                request.getPhone(),
                request.getRole(),
                request.getAircraftTypeRating().trim(),
                request.getLicenseNumber().trim(),
                request.getLicenseExpiry(),
                request.getMedicalExpiry(),
                request.getTotalFlightHours()
        );

        CrewMember saved = crewRepository.save(crew);

        auditService.logAction(
                "CREATE_CREW_MEMBER",
                "CrewMember",
                saved.getId().toString(),
                null,
                "Enrolled crew member " + saved.getFullName() + " (" + saved.getEmployeeId() + ") - " + saved.getRole(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrewMemberDto> getAllCrewMembers() {
        return crewRepository.findByActiveTrue().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CrewMemberDto getCrewMemberById(Long id) {
        CrewMember crew = crewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CrewMember", "id", id));
        return toDto(crew);
    }

    @Override
    @Transactional(readOnly = true)
    public FtlComplianceResultDto checkFtlCompliance(Long crewMemberId, Long flightId) {
        CrewMember crew = crewRepository.findById(crewMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("CrewMember", "id", crewMemberId));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        List<String> violations = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 1. License Expiry Check
        boolean licenseValid = crew.getLicenseExpiry().isAfter(today);
        if (!licenseValid) {
            violations.add("Aviation license expired on " + crew.getLicenseExpiry());
        }

        // 2. Medical Expiry Check
        boolean medicalValid = crew.getMedicalExpiry().isAfter(today);
        if (!medicalValid) {
            violations.add("Aviation medical certificate expired on " + crew.getMedicalExpiry());
        }

        // 3. Aircraft Type Rating Match Check
        String acModel = flight.getAircraft().getModel().getModelName().toLowerCase();
        String crewRating = crew.getAircraftTypeRating().toLowerCase();
        boolean typeRatingValid = crewRating.contains(acModel) || acModel.contains(crewRating) || crewRating.contains("all");
        if (!typeRatingValid) {
            violations.add("Crew type rating (" + crew.getAircraftTypeRating() + ") does not match flight aircraft (" + flight.getAircraft().getModel().getModelName() + ")");
        }

        // 4. Flight Duty Period (FDP) & Duty Timings
        Instant reportTime = flight.getScheduledDepartureTime().minus(90, ChronoUnit.MINUTES);
        Instant releaseTime = flight.getScheduledArrivalTime().plus(45, ChronoUnit.MINUTES);
        int dutyMinutes = (int) Duration.between(reportTime, releaseTime).toMinutes();
        int maxFdpMinutes = 840; // 14 hours FAA/EASA standard single-sector FDP

        if (dutyMinutes > maxFdpMinutes) {
            violations.add("Projected Flight Duty Period (" + dutyMinutes + " mins) exceeds regulatory 14-hour limit (840 mins)");
        }

        // 5. Rest Period Since Last Duty
        double restHours = 999.0;
        double minRestHours = 10.0;
        if (crew.getLastDutyEnd() != null) {
            restHours = Duration.between(crew.getLastDutyEnd(), reportTime).toMinutes() / 60.0;
            if (restHours < minRestHours) {
                violations.add(String.format("Insufficient rest period between duties: %.1f hours (Minimum 10.0 hours required)", restHours));
            }
        }

        // 6. Schedule Overlap Check
        List<CrewRosterAssignment> overlaps = rosterRepository.findOverlappingAssignments(crewMemberId, reportTime, releaseTime);
        if (!overlaps.isEmpty()) {
            violations.add("Crew member has overlapping active duty assignment on flight " + overlaps.get(0).getFlight().getFlightNumber());
        }

        boolean compliant = violations.isEmpty();

        return new FtlComplianceResultDto(
                crew.getId(),
                crew.getEmployeeId(),
                crew.getFullName(),
                compliant,
                restHours > 500.0 ? 24.0 : restHours,
                minRestHours,
                dutyMinutes,
                maxFdpMinutes,
                licenseValid,
                medicalValid,
                typeRatingValid,
                violations
        );
    }

    @Override
    @Transactional
    public RosterAssignmentDto assignCrewToFlight(AssignCrewRequest request) {
        FtlComplianceResultDto compliance = checkFtlCompliance(request.getCrewMemberId(), request.getFlightId());
        if (!compliance.isCompliant()) {
            throw new BusinessRuleException(
                    "Cannot assign crew: FTL / Qualification violations detected: " + String.join("; ", compliance.getViolations()));
        }

        CrewMember crew = crewRepository.findById(request.getCrewMemberId()).orElseThrow();
        Flight flight = flightRepository.findById(request.getFlightId()).orElseThrow();

        // Check duplicate assignment
        if (rosterRepository.findByCrewMemberIdAndFlightId(crew.getId(), flight.getId()).isPresent()) {
            throw new ConflictException("Crew member is already assigned to this flight");
        }

        Instant reportTime = flight.getScheduledDepartureTime().minus(90, ChronoUnit.MINUTES);
        Instant releaseTime = flight.getScheduledArrivalTime().plus(45, ChronoUnit.MINUTES);
        int dutyMinutes = (int) Duration.between(reportTime, releaseTime).toMinutes();

        CrewRosterAssignment assignment = new CrewRosterAssignment(
                crew,
                flight,
                request.getRoleOnFlight(),
                reportTime,
                releaseTime,
                dutyMinutes
        );
        CrewRosterAssignment saved = rosterRepository.save(assignment);

        // Update crew member lastDutyEnd to releaseTime
        crew.setLastDutyEnd(releaseTime);
        crewRepository.save(crew);

        auditService.logAction(
                "ROSTER_CREW_MEMBER",
                "CrewRosterAssignment",
                saved.getId().toString(),
                null,
                "Assigned " + crew.getFullName() + " as " + request.getRoleOnFlight() + " on flight " + flight.getFlightNumber(),
                null,
                null
        );

        return toRosterDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RosterAssignmentDto> getRosterByFlight(Long flightId) {
        return rosterRepository.findByFlightId(flightId).stream()
                .map(this::toRosterDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RosterAssignmentDto> getRosterByCrewMember(Long crewMemberId) {
        return rosterRepository.findByCrewMemberId(crewMemberId).stream()
                .map(this::toRosterDto)
                .toList();
    }

    private CrewMemberDto toDto(CrewMember c) {
        return new CrewMemberDto(
                c.getId(),
                c.getEmployeeId(),
                c.getFirstName(),
                c.getLastName(),
                c.getEmail(),
                c.getPhone(),
                c.getRole(),
                c.getAircraftTypeRating(),
                c.getLicenseNumber(),
                c.getLicenseExpiry(),
                c.getMedicalExpiry(),
                c.getTotalFlightHours(),
                c.getLastDutyEnd(),
                c.isActive()
        );
    }

    private RosterAssignmentDto toRosterDto(CrewRosterAssignment r) {
        return new RosterAssignmentDto(
                r.getId(),
                r.getCrewMember().getId(),
                r.getCrewMember().getEmployeeId(),
                r.getCrewMember().getFullName(),
                r.getRoleOnFlight(),
                r.getFlight().getId(),
                r.getFlight().getFlightNumber(),
                r.getReportTime(),
                r.getReleaseTime(),
                r.getDutyDurationMinutes(),
                r.getStatus()
        );
    }
}
