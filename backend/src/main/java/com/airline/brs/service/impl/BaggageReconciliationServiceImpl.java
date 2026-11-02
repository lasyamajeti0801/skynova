package com.airline.brs.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.baggage.entity.BaggageItem;
import com.airline.baggage.enums.BaggageStatus;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.brs.dto.BaggageTrackingScanEventDto;
import com.airline.brs.dto.RecordBaggageScanRequest;
import com.airline.brs.dto.SecurityScreeningLaneDto;
import com.airline.brs.entity.BaggageTrackingScanEvent;
import com.airline.brs.entity.SecurityScreeningLane;
import com.airline.brs.enums.BrsCheckpointType;
import com.airline.brs.repository.BaggageTrackingScanEventRepository;
import com.airline.brs.repository.SecurityScreeningLaneRepository;
import com.airline.brs.service.BaggageReconciliationService;
import com.airline.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BaggageReconciliationServiceImpl implements BaggageReconciliationService {

    private final BaggageTrackingScanEventRepository scanRepository;
    private final SecurityScreeningLaneRepository laneRepository;
    private final BaggageItemRepository baggageRepository;
    private final AuditService auditService;

    public BaggageReconciliationServiceImpl(
            BaggageTrackingScanEventRepository scanRepository,
            SecurityScreeningLaneRepository laneRepository,
            BaggageItemRepository baggageRepository,
            AuditService auditService) {
        this.scanRepository = scanRepository;
        this.laneRepository = laneRepository;
        this.baggageRepository = baggageRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public BaggageTrackingScanEventDto recordScan(RecordBaggageScanRequest request) {
        BaggageItem baggage = baggageRepository.findById(request.getBaggageId())
                .orElseThrow(() -> new ResourceNotFoundException("BaggageItem", "id", request.getBaggageId()));

        if (request.getTrackingCheckpoint() == BrsCheckpointType.AIRCRAFT_BULK_LOADED) {
            baggage.setStatus(BaggageStatus.LOADED);
            baggageRepository.save(baggage);
        } else if (request.getTrackingCheckpoint() == BrsCheckpointType.ARRIVALS_CAROUSEL) {
            baggage.setStatus(BaggageStatus.CAROUSEL_DELIVERED);
            baggageRepository.save(baggage);
        }

        BaggageTrackingScanEvent event = new BaggageTrackingScanEvent(
                baggage,
                request.getTrackingCheckpoint(),
                request.getScannerDeviceId(),
                Instant.now(),
                request.getLocationRef(),
                request.isSecurityCleared()
        );

        BaggageTrackingScanEvent saved = scanRepository.save(event);

        auditService.logAction(
                "BRS_BAGGAGE_SCAN",
                "BaggageTrackingScanEvent",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "BRS event " + request.getTrackingCheckpoint() + " scanned for bag " + baggage.getTagNumber(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaggageTrackingScanEventDto> getScanHistoryByBaggage(Long baggageId) {
        return scanRepository.findByBaggageIdOrderByScanTimestampAsc(baggageId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SecurityScreeningLaneDto> getScreeningLanesByAirport(Long airportId) {
        return laneRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    private BaggageTrackingScanEventDto toDto(BaggageTrackingScanEvent e) {
        return new BaggageTrackingScanEventDto(
                e.getId(),
                e.getBaggage().getId(),
                e.getBaggage().getTagNumber(),
                e.getTrackingCheckpoint(),
                e.getTrackingCheckpoint().getDescription(),
                e.getScannerDeviceId(),
                e.getScanTimestamp(),
                e.getLocationRef(),
                e.isSecurityCleared()
        );
    }

    private SecurityScreeningLaneDto toDto(SecurityScreeningLane l) {
        return new SecurityScreeningLaneDto(
                l.getId(),
                l.getAirport().getId(),
                l.getAirport().getIataCode(),
                l.getLaneIdentifier(),
                l.getEdsScannerModel(),
                l.getScreeningThroughputBagsPerHour(),
                l.isOperational()
        );
    }
}
