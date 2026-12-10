package com.airline.maintenance.service.impl;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.audit.service.AuditService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.maintenance.dto.AirworthinessCheckResultDto;
import com.airline.maintenance.dto.CloseMaintenanceLogRequest;
import com.airline.maintenance.dto.CreateMaintenanceLogRequest;
import com.airline.maintenance.dto.MaintenanceLogDto;
import com.airline.maintenance.entity.AircraftMaintenanceLog;
import com.airline.maintenance.enums.MaintenanceStatus;
import com.airline.maintenance.repository.AircraftMaintenanceLogRepository;
import com.airline.maintenance.service.AircraftMaintenanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AircraftMaintenanceServiceImpl implements AircraftMaintenanceService {

    private static final AtomicLong LOG_SEQUENCE = new AtomicLong(System.currentTimeMillis() % 100000);

    private final AircraftMaintenanceLogRepository logRepository;
    private final AircraftRepository aircraftRepository;
    private final AuditService auditService;

    public AircraftMaintenanceServiceImpl(
            AircraftMaintenanceLogRepository logRepository,
            AircraftRepository aircraftRepository,
            AuditService auditService) {
        this.logRepository = logRepository;
        this.aircraftRepository = aircraftRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public MaintenanceLogDto createLog(CreateMaintenanceLogRequest request) {
        Aircraft aircraft = aircraftRepository.findById(request.getAircraftId())
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", request.getAircraftId()));

        String logNumber = "TLB-" + Year.now().getValue() + "-" + String.format("%05d", LOG_SEQUENCE.incrementAndGet());

        AircraftMaintenanceLog log = new AircraftMaintenanceLog(
                aircraft,
                logNumber,
                request.getLogType(),
                request.getTitle().trim(),
                request.getDescription().trim(),
                request.getMelCategory(),
                request.isGrounding(),
                request.getReportedByPilot()
        );

        AircraftMaintenanceLog saved = logRepository.save(log);

        auditService.logAction(
                "CREATE_MAINTENANCE_LOG",
                "AircraftMaintenanceLog",
                saved.getId().toString(),
                null,
                "Created maintenance log " + logNumber + " (" + request.getLogType() + ") for aircraft " + aircraft.getRegistrationNumber() + (request.isGrounding() ? " [GROUNDING]" : ""),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public MaintenanceLogDto closeLog(String logNumber, CloseMaintenanceLogRequest request) {
        AircraftMaintenanceLog log = logRepository.findByLogNumber(logNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("AircraftMaintenanceLog", "logNumber", logNumber));

        MaintenanceStatus oldStatus = log.getStatus();
        log.setStatus(request.getStatus());
        log.setCertifiedByEngineer(request.getCertifiedByEngineer());
        log.setActionTaken(request.getActionTaken());
        if (request.getStatus() == MaintenanceStatus.CLOSED || request.getStatus() == MaintenanceStatus.DEFERRED) {
            log.setClosedAt(Instant.now());
        }

        AircraftMaintenanceLog saved = logRepository.save(log);

        auditService.logAction(
                "CLOSE_MAINTENANCE_LOG",
                "AircraftMaintenanceLog",
                saved.getId().toString(),
                oldStatus.name(),
                request.getStatus().name(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceLogDto getLogByNumber(String logNumber) {
        AircraftMaintenanceLog log = logRepository.findByLogNumber(logNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("AircraftMaintenanceLog", "logNumber", logNumber));
        return toDto(log);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceLogDto> getLogsByAircraft(Long aircraftId) {
        return logRepository.findByAircraftIdOrderByReportedAtDesc(aircraftId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AirworthinessCheckResultDto checkAircraftAirworthiness(Long aircraftId) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", aircraftId));

        List<AircraftMaintenanceLog> allLogs = logRepository.findByAircraftIdOrderByReportedAtDesc(aircraftId);
        List<AircraftMaintenanceLog> groundingLogs = allLogs.stream()
                .filter(l -> l.isGrounding() && l.getStatus() != MaintenanceStatus.CLOSED)
                .toList();

        long openCount = allLogs.stream()
                .filter(l -> l.getStatus() == MaintenanceStatus.OPEN || l.getStatus() == MaintenanceStatus.IN_PROGRESS)
                .count();

        boolean airworthy = groundingLogs.isEmpty();

        List<MaintenanceLogDto> groundingDtos = groundingLogs.stream().map(this::toDto).toList();

        return new AirworthinessCheckResultDto(
                aircraft.getId(),
                aircraft.getRegistrationNumber(),
                aircraft.getModel().getModelName(),
                airworthy,
                groundingLogs.size(),
                openCount,
                groundingDtos
        );
    }

    private MaintenanceLogDto toDto(AircraftMaintenanceLog m) {
        return new MaintenanceLogDto(
                m.getId(),
                m.getAircraft().getId(),
                m.getAircraft().getRegistrationNumber(),
                m.getAircraft().getModel().getModelName(),
                m.getLogNumber(),
                m.getLogType(),
                m.getTitle(),
                m.getDescription(),
                m.getMelCategory(),
                m.isGrounding(),
                m.getStatus(),
                m.getReportedByPilot(),
                m.getCertifiedByEngineer(),
                m.getActionTaken(),
                m.getReportedAt(),
                m.getClosedAt()
        );
    }
}
