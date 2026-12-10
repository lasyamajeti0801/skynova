package com.airline.flight.service.impl;

import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.dto.FlightTurnaroundDto;
import com.airline.flight.dto.UpdateTurnaroundRequest;
import com.airline.flight.entity.FlightTurnaround;
import com.airline.flight.repository.FlightTurnaroundRepository;
import com.airline.flight.service.FlightTurnaroundService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlightTurnaroundServiceImpl implements FlightTurnaroundService {

    private final FlightTurnaroundRepository turnaroundRepository;

    public FlightTurnaroundServiceImpl(FlightTurnaroundRepository turnaroundRepository) {
        this.turnaroundRepository = turnaroundRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public FlightTurnaroundDto getTurnaroundByFlight(Long flightId) {
        FlightTurnaround turnaround = turnaroundRepository.findByFlightId(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("FlightTurnaround", "flightId", flightId));
        return toDto(turnaround);
    }

    @Override
    @Transactional
    public FlightTurnaroundDto updateMilestones(Long flightId, UpdateTurnaroundRequest request) {
        FlightTurnaround turnaround = turnaroundRepository.findByFlightId(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("FlightTurnaround", "flightId", flightId));

        if (request.getCleaningCompleted() != null) {
            turnaround.setCleaningCompleted(request.getCleaningCompleted());
        }
        if (request.getRefuelingCompleted() != null) {
            turnaround.setRefuelingCompleted(request.getRefuelingCompleted());
        }
        if (request.getCateringCompleted() != null) {
            turnaround.setCateringCompleted(request.getCateringCompleted());
        }
        if (request.getBaggageLoaded() != null) {
            turnaround.setBaggageLoaded(request.getBaggageLoaded());
        }
        if (request.getBoardingCommenced() != null) {
            turnaround.setBoardingCommenced(request.getBoardingCommenced());
        }
        if (request.getNotes() != null) {
            turnaround.setTurnaroundNotes(request.getNotes().trim());
        }

        FlightTurnaround saved = turnaroundRepository.save(turnaround);
        return toDto(saved);
    }

    private FlightTurnaroundDto toDto(FlightTurnaround t) {
        String gateNumber = t.getGate() != null ? t.getGate().getGateNumber() : "UNASSIGNED";
        Long gateId = t.getGate() != null ? t.getGate().getId() : null;

        return new FlightTurnaroundDto(
                t.getId(),
                t.getFlight().getId(),
                t.getFlight().getFlightNumber(),
                t.getAircraft().getId(),
                t.getAircraft().getRegistrationNumber(),
                gateId,
                gateNumber,
                t.getTargetDepartureTime(),
                t.isCleaningCompleted(),
                t.isRefuelingCompleted(),
                t.isCateringCompleted(),
                t.isBaggageLoaded(),
                t.isBoardingCommenced(),
                t.getCompletionPercentage(),
                t.getTurnaroundNotes()
        );
    }
}
