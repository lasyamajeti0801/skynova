package com.airline.engineering.service.impl;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.audit.service.AuditService;
import com.airline.engineering.dto.AircraftRotablePartDto;
import com.airline.engineering.dto.AircraftTechLogEntryDto;
import com.airline.engineering.dto.CreateTechLogEntryRequest;
import com.airline.engineering.entity.AircraftRotablePart;
import com.airline.engineering.entity.AircraftTechLogEntry;
import com.airline.engineering.enums.PartServiceabilityStatus;
import com.airline.engineering.repository.AircraftRotablePartRepository;
import com.airline.engineering.repository.AircraftTechLogEntryRepository;
import com.airline.engineering.service.AircraftEngineeringService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class AircraftEngineeringServiceImpl implements AircraftEngineeringService {

    private final AircraftTechLogEntryRepository techLogRepository;
    private final AircraftRotablePartRepository partRepository;
    private final AircraftRepository aircraftRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public AircraftEngineeringServiceImpl(
            AircraftTechLogEntryRepository techLogRepository,
            AircraftRotablePartRepository partRepository,
            AircraftRepository aircraftRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.techLogRepository = techLogRepository;
        this.partRepository = partRepository;
        this.aircraftRepository = aircraftRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public AircraftTechLogEntryDto createTechLogEntry(CreateTechLogEntryRequest request) {
        Aircraft aircraft = aircraftRepository.findById(request.getAircraftId())
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", request.getAircraftId()));

        Flight flight = null;
        if (request.getFlightId() != null) {
            flight = flightRepository.findById(request.getFlightId()).orElse(null);
        }

        String logNum = "TL-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        AircraftTechLogEntry entry = new AircraftTechLogEntry(
                aircraft,
                logNum,
                flight,
                request.getDefectDescription(),
                request.getMelItemReference(),
                request.getMelRectificationCategory(),
                request.getCorrectiveActionTaken(),
                request.getLicensedEngineerLicenseNumber(),
                request.isDeferralOpen()
        );

        AircraftTechLogEntry saved = techLogRepository.save(entry);

        auditService.logAction(
                "CREATE_TECH_LOG",
                "AircraftTechLogEntry",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Logged defect " + logNum + " on tail " + aircraft.getRegistrationNumber() + (request.isDeferralOpen() ? " [MEL DEFERRED]" : " [CLOSED]"),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AircraftTechLogEntryDto> getTechLogByAircraft(Long aircraftId) {
        return techLogRepository.findByAircraftIdOrderByCreatedAtDesc(aircraftId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AircraftTechLogEntryDto> getOpenDeferrals() {
        return techLogRepository.findByIsDeferralOpenTrue().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public AircraftTechLogEntryDto closeDeferral(String logNumber, String correctiveAction, String engineerLicense) {
        AircraftTechLogEntry entry = techLogRepository.findByLogNumber(logNumber)
                .orElseThrow(() -> new ResourceNotFoundException("AircraftTechLogEntry", "logNumber", logNumber));

        entry.setDeferralOpen(false);
        entry.setCorrectiveActionTaken(correctiveAction);
        entry.setLicensedEngineerLicenseNumber(engineerLicense);

        AircraftTechLogEntry saved = techLogRepository.save(entry);

        auditService.logAction(
                "RECTIFY_TECH_LOG_DEFERRAL",
                "AircraftTechLogEntry",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Rectified and signed off techlog deferral " + logNumber + " by AME " + engineerLicense,
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AircraftRotablePartDto> getPartsByAircraft(Long aircraftId) {
        return partRepository.findByCurrentInstalledAircraftId(aircraftId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AircraftRotablePartDto> getUnserviceableParts() {
        return partRepository.findByServiceabilityStatus(PartServiceabilityStatus.UNSERVICEABLE).stream()
                .map(this::toDto)
                .toList();
    }

    private AircraftTechLogEntryDto toDto(AircraftTechLogEntry e) {
        return new AircraftTechLogEntryDto(
                e.getId(),
                e.getAircraft().getId(),
                e.getAircraft().getRegistrationNumber(),
                e.getLogNumber(),
                e.getFlight() != null ? e.getFlight().getId() : null,
                e.getFlight() != null ? e.getFlight().getFlightNumber() : null,
                e.getDefectDescription(),
                e.getMelItemReference(),
                e.getMelRectificationCategory(),
                e.getMelRectificationCategory() != null ? e.getMelRectificationCategory().getDescription() : null,
                e.getCorrectiveActionTaken(),
                e.getLicensedEngineerLicenseNumber(),
                e.isDeferralOpen(),
                e.getCreatedAt()
        );
    }

    private AircraftRotablePartDto toDto(AircraftRotablePart p) {
        return new AircraftRotablePartDto(
                p.getId(),
                p.getPartNumber(),
                p.getSerialNumber(),
                p.getPartName(),
                p.getCurrentInstalledAircraft() != null ? p.getCurrentInstalledAircraft().getId() : null,
                p.getCurrentInstalledAircraft() != null ? p.getCurrentInstalledAircraft().getRegistrationNumber() : null,
                p.getFlightHoursAccumulated(),
                p.getFlightCyclesAccumulated(),
                p.getTimeBeforeOverhaulHours(),
                p.getServiceabilityStatus(),
                p.getServiceabilityStatus().getDescription()
        );
    }
}
