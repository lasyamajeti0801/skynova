package com.airline.checkin.service.impl;

import com.airline.airport.entity.Gate;
import com.airline.airport.repository.GateRepository;
import com.airline.audit.service.AuditService;
import com.airline.checkin.dto.BoardingManifestDto;
import com.airline.checkin.dto.GateScanRequest;
import com.airline.checkin.dto.GateScanResponse;
import com.airline.checkin.entity.BoardingPass;
import com.airline.checkin.entity.CheckInRecord;
import com.airline.checkin.enums.CheckInStatus;
import com.airline.checkin.repository.BoardingPassRepository;
import com.airline.checkin.repository.CheckInRecordRepository;
import com.airline.checkin.service.GateBoardingService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class GateBoardingServiceImpl implements GateBoardingService {

    private final CheckInRecordRepository checkInRepository;
    private final BoardingPassRepository boardingPassRepository;
    private final FlightRepository flightRepository;
    private final GateRepository gateRepository;
    private final AuditService auditService;

    public GateBoardingServiceImpl(
            CheckInRecordRepository checkInRepository,
            BoardingPassRepository boardingPassRepository,
            FlightRepository flightRepository,
            GateRepository gateRepository,
            AuditService auditService) {
        this.checkInRepository = checkInRepository;
        this.boardingPassRepository = boardingPassRepository;
        this.flightRepository = flightRepository;
        this.gateRepository = gateRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public GateScanResponse scanBoardingPass(GateScanRequest request) {
        String cleanPayload = request.getBarcodePayload().trim();

        // Match check-in by exact barcode or contained ticket substring
        Optional<CheckInRecord> recordOpt = checkInRepository.findByBarcodePayload(cleanPayload);
        if (recordOpt.isEmpty()) {
            recordOpt = boardingPassRepository.findByBoardingPassNumber(cleanPayload)
                    .map(BoardingPass::getCheckInRecord);
        }

        if (recordOpt.isEmpty()) {
            return new GateScanResponse(
                    false,
                    "Unknown Traveler",
                    "UNKNOWN",
                    "N/A",
                    0,
                    "N/A",
                    "REJECTED",
                    Instant.now(),
                    "Invalid boarding pass barcode data"
            );
        }

        CheckInRecord record = recordOpt.get();
        Flight flight = record.getFlight();

        BoardingPass bp = boardingPassRepository.findByCheckInRecordId(record.getId())
                .orElseThrow(() -> new IllegalStateException("Boarding pass not found for record"));

        // Duplicate Scan Check
        if (record.getCheckInStatus() == CheckInStatus.BOARDED) {
            return new GateScanResponse(
                    false,
                    record.getPassenger().getFullName(),
                    flight.getFlightNumber(),
                    record.getSeat().getSeatNumber(),
                    record.getSequenceNumber(),
                    bp.getBoardingGroup(),
                    "DUPLICATE_SCAN",
                    record.getBoardedAt(),
                    "WARNING: Passenger already passed gate scan at " + record.getBoardedAt()
            );
        }

        // Assign Gate if provided
        if (request.getGateId() != null) {
            Gate gate = gateRepository.findById(request.getGateId()).orElse(null);
            if (gate != null) {
                record.setGate(gate);
            }
        }

        // Mark as BOARDED
        record.setCheckInStatus(CheckInStatus.BOARDED);
        record.setBoardedAt(Instant.now());
        checkInRepository.save(record);

        auditService.logAction(
                "GATE_SCAN_BOARD",
                "CheckInRecord",
                record.getId().toString(),
                CheckInStatus.CHECKED_IN.name(),
                CheckInStatus.BOARDED.name(),
                null,
                null
        );

        return new GateScanResponse(
                true,
                record.getPassenger().getFullName(),
                flight.getFlightNumber(),
                record.getSeat().getSeatNumber(),
                record.getSequenceNumber(),
                bp.getBoardingGroup(),
                "BOARDED",
                record.getBoardedAt(),
                "Access granted: Welcome aboard flight " + flight.getFlightNumber()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public BoardingManifestDto getBoardingManifest(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        List<CheckInRecord> records = checkInRepository.findByFlightId(flightId);

        int totalCheckedIn = records.size();
        int totalBoarded = (int) records.stream()
                .filter(r -> r.getCheckInStatus() == CheckInStatus.BOARDED)
                .count();
        int remaining = totalCheckedIn - totalBoarded;
        double completionRate = totalCheckedIn > 0 ? ((double) totalBoarded / totalCheckedIn) * 100.0 : 0.0;

        List<BoardingManifestDto.ManifestPassengerItem> items = records.stream()
                .map(r -> {
                    String group = boardingPassRepository.findByCheckInRecordId(r.getId())
                            .map(BoardingPass::getBoardingGroup)
                            .orElse("GROUP 3");

                    return new BoardingManifestDto.ManifestPassengerItem(
                            r.getId(),
                            r.getPassenger().getFullName(),
                            r.getSeat().getSeatNumber(),
                            r.getSequenceNumber(),
                            r.getCheckInStatus().name(),
                            group
                    );
                })
                .toList();

        return new BoardingManifestDto(
                flightId,
                flight.getFlightNumber(),
                totalCheckedIn,
                totalBoarded,
                remaining,
                Math.round(completionRate * 10.0) / 10.0,
                items
        );
    }
}
