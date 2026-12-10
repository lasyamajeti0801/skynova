package com.airline.flight.service.impl;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.airline.entity.Airline;
import com.airline.airline.repository.AirlineRepository;
import com.airline.airport.entity.Gate;
import com.airline.airport.entity.Runway;
import com.airline.airport.enums.GateStatus;
import com.airline.airport.enums.RunwayStatus;
import com.airline.airport.repository.GateRepository;
import com.airline.airport.repository.RunwayMaintenanceWindowRepository;
import com.airline.airport.repository.RunwayRepository;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.dto.CreateFlightRequest;
import com.airline.flight.dto.FlightDelayRequest;
import com.airline.flight.dto.FlightDto;
import com.airline.flight.dto.GateAssignmentRequest;
import com.airline.flight.dto.RunwayAssignmentRequest;
import com.airline.flight.dto.UpdateFlightStatusRequest;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.FlightStatusEvent;
import com.airline.flight.entity.FlightTurnaround;
import com.airline.flight.entity.Route;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.enums.RouteStatus;
import com.airline.flight.repository.FlightRepository;
import com.airline.flight.repository.FlightStatusEventRepository;
import com.airline.flight.repository.FlightTurnaroundRepository;
import com.airline.flight.repository.RouteRepository;
import com.airline.flight.service.FlightOperationsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class FlightOperationsServiceImpl implements FlightOperationsService {

    private static final Duration TURNAROUND_BUFFER = Duration.ofMinutes(45);
    private static final Duration GATE_OCCUPANCY_BUFFER = Duration.ofMinutes(45);

    private final FlightRepository flightRepository;
    private final RouteRepository routeRepository;
    private final AirlineRepository airlineRepository;
    private final AircraftRepository aircraftRepository;
    private final GateRepository gateRepository;
    private final RunwayRepository runwayRepository;
    private final RunwayMaintenanceWindowRepository maintenanceWindowRepository;
    private final SeatRepository seatRepository;
    private final FlightStatusEventRepository eventRepository;
    private final FlightTurnaroundRepository turnaroundRepository;
    private final AuditService auditService;

    public FlightOperationsServiceImpl(
            FlightRepository flightRepository,
            RouteRepository routeRepository,
            AirlineRepository airlineRepository,
            AircraftRepository aircraftRepository,
            GateRepository gateRepository,
            RunwayRepository runwayRepository,
            RunwayMaintenanceWindowRepository maintenanceWindowRepository,
            SeatRepository seatRepository,
            FlightStatusEventRepository eventRepository,
            FlightTurnaroundRepository turnaroundRepository,
            AuditService auditService) {
        this.flightRepository = flightRepository;
        this.routeRepository = routeRepository;
        this.airlineRepository = airlineRepository;
        this.aircraftRepository = aircraftRepository;
        this.gateRepository = gateRepository;
        this.runwayRepository = runwayRepository;
        this.maintenanceWindowRepository = maintenanceWindowRepository;
        this.seatRepository = seatRepository;
        this.eventRepository = eventRepository;
        this.turnaroundRepository = turnaroundRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FlightDto> getAllFlights(Pageable pageable) {
        Page<FlightDto> page = flightRepository.findAll(pageable).map(this::toFlightDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public FlightDto getFlightById(Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", id));
        return toFlightDto(flight);
    }

    @Override
    @Transactional(readOnly = true)
    public FlightDto getFlightByNumberAndDeparture(String flightNumber, Instant departureTime) {
        Flight flight = flightRepository.findByFlightNumberAndScheduledDepartureTime(flightNumber, departureTime)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "flightNumber", flightNumber));
        return toFlightDto(flight);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlightDto> searchFlights(String originIata, String destinationIata, Instant startDate, Instant endDate) {
        return flightRepository.searchFlights(originIata.trim(), destinationIata.trim(), startDate, endDate).stream()
                .map(this::toFlightDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlightDto> getAirportRadarFlights(Long airportId) {
        Instant now = Instant.now();
        Instant minus2Hours = now.minus(2, ChronoUnit.HOURS);
        Instant plus24Hours = now.plus(24, ChronoUnit.HOURS);

        return flightRepository.findAirportRadarFlights(airportId, minus2Hours, plus24Hours).stream()
                .map(this::toFlightDto)
                .toList();
    }

    @Override
    @Transactional
    public FlightDto scheduleFlight(CreateFlightRequest request) {
        // 1. Invariant: Arrival must be after Departure
        if (!request.getScheduledArrivalTime().isAfter(request.getScheduledDepartureTime())) {
            throw new BusinessRuleException("Scheduled arrival time must be strictly after scheduled departure time");
        }

        // 2. Invariant: No duplicate flight number at the exact same departure timestamp
        if (flightRepository.existsByFlightNumberAndScheduledDepartureTime(
                request.getFlightNumber(), request.getScheduledDepartureTime())) {
            throw new ConflictException("Flight " + request.getFlightNumber() +
                    " is already scheduled for departure at " + request.getScheduledDepartureTime());
        }

        // 3. Entity Lookups
        Airline airline = airlineRepository.findById(request.getAirlineId())
                .orElseThrow(() -> new ResourceNotFoundException("Airline", "id", request.getAirlineId()));
        Route route = routeRepository.findById(request.getRouteId())
                .orElseThrow(() -> new ResourceNotFoundException("Route", "id", request.getRouteId()));
        Aircraft aircraft = aircraftRepository.findById(request.getAircraftId())
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", request.getAircraftId()));

        if (route.getStatus() != RouteStatus.ACTIVE) {
            throw new BusinessRuleException("Cannot schedule flights on suspended or inactive routes");
        }

        if (!aircraft.getStatus().isFlightEligible()) {
            throw new BusinessRuleException("Aircraft " + aircraft.getRegistrationNumber() +
                    " is currently in " + aircraft.getStatus() + " status and cannot be scheduled for flights");
        }

        // 4. Invariant: Aircraft Schedule Conflict Prevention (with 45 min buffer)
        Instant bufferedStart = request.getScheduledDepartureTime().minus(TURNAROUND_BUFFER);
        Instant bufferedEnd = request.getScheduledArrivalTime().plus(TURNAROUND_BUFFER);

        List<Flight> aircraftConflicts = flightRepository.findConflictingFlightsForAircraft(
                aircraft.getId(), bufferedStart, bufferedEnd, null);

        if (!aircraftConflicts.isEmpty()) {
            Flight conflicting = aircraftConflicts.get(0);
            throw new ConflictException("Aircraft " + aircraft.getRegistrationNumber() +
                    " is already assigned to flight " + conflicting.getFlightNumber() +
                    " during this schedule window (including 45-min turnaround buffer)");
        }

        // 5. Invariant: Gate Conflict Prevention (if gate is pre-assigned)
        Gate depGate = null;
        if (request.getDepartureGateId() != null) {
            depGate = gateRepository.findById(request.getDepartureGateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Gate", "id", request.getDepartureGateId()));

            Instant gateStart = request.getScheduledDepartureTime().minus(GATE_OCCUPANCY_BUFFER);
            Instant gateEnd = request.getScheduledDepartureTime();
            List<Flight> gateConflicts = flightRepository.findConflictingFlightsForGate(depGate.getId(), gateStart, gateEnd, null);
            if (!gateConflicts.isEmpty()) {
                throw new ConflictException("Gate " + depGate.getGateNumber() + " is already occupied during this departure window");
            }
        }

        Gate arrGate = null;
        if (request.getArrivalGateId() != null) {
            arrGate = gateRepository.findById(request.getArrivalGateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Gate", "id", request.getArrivalGateId()));
        }

        // 6. Invariant: Runway Maintenance Blackout Prevention
        Runway depRunway = null;
        if (request.getDepartureRunwayId() != null) {
            depRunway = runwayRepository.findById(request.getDepartureRunwayId())
                    .orElseThrow(() -> new ResourceNotFoundException("Runway", "id", request.getDepartureRunwayId()));

            if (depRunway.getStatus() != RunwayStatus.OPERATIONAL) {
                throw new BusinessRuleException("Departure runway " + depRunway.getRunwayIdentifier() + " is not operational");
            }
            if (maintenanceWindowRepository.hasActiveMaintenance(
                    depRunway.getId(), request.getScheduledDepartureTime().minus(15, ChronoUnit.MINUTES), request.getScheduledDepartureTime().plus(15, ChronoUnit.MINUTES))) {
                throw new ConflictException("Departure runway " + depRunway.getRunwayIdentifier() + " is under scheduled maintenance at departure time");
            }
        }

        Runway arrRunway = null;
        if (request.getArrivalRunwayId() != null) {
            arrRunway = runwayRepository.findById(request.getArrivalRunwayId())
                    .orElseThrow(() -> new ResourceNotFoundException("Runway", "id", request.getArrivalRunwayId()));
        }

        // 7. Calculate initial available seats from physical aircraft configuration
        int economyCount = seatRepository.findByAircraftIdAndCabinClass(aircraft.getId(), CabinClass.ECONOMY).size();
        int businessCount = seatRepository.findByAircraftIdAndCabinClass(aircraft.getId(), CabinClass.BUSINESS).size();
        int firstCount = seatRepository.findByAircraftIdAndCabinClass(aircraft.getId(), CabinClass.FIRST).size();
        int premEconCount = seatRepository.findByAircraftIdAndCabinClass(aircraft.getId(), CabinClass.PREMIUM_ECONOMY).size();
        economyCount += premEconCount; // Combine for economy tier pool

        Flight flight = new Flight(
                request.getFlightNumber().toUpperCase().trim(),
                airline,
                route,
                aircraft,
                request.getScheduledDepartureTime(),
                request.getScheduledArrivalTime(),
                request.getBaseFare()
        );

        flight.setDepartureGate(depGate);
        flight.setArrivalGate(arrGate);
        flight.setDepartureRunway(depRunway);
        flight.setArrivalRunway(arrRunway);
        flight.setEconomySeatsAvailable(economyCount);
        flight.setBusinessSeatsAvailable(businessCount);
        flight.setFirstClassSeatsAvailable(firstCount);

        Flight savedFlight = flightRepository.save(flight);

        // 8. Auto-create turnaround tracking milestone record
        FlightTurnaround turnaround = new FlightTurnaround(
                savedFlight, aircraft, depGate, savedFlight.getScheduledDepartureTime());
        turnaroundRepository.save(turnaround);

        // 9. Initial state machine event
        FlightStatusEvent event = new FlightStatusEvent(
                savedFlight, null, FlightStatus.SCHEDULED, "SYSTEM", "Initial schedule creation");
        eventRepository.save(event);

        auditService.logAction(
                "SCHEDULE_FLIGHT",
                "Flight",
                savedFlight.getId().toString(),
                null,
                "Scheduled flight " + savedFlight.getFlightNumber() + " (" + route.getOriginAirport().getIataCode() +
                        " -> " + route.getDestinationAirport().getIataCode() + ")",
                null,
                null
        );

        return toFlightDto(savedFlight);
    }

    @Override
    @Transactional
    public FlightDto updateFlightStatus(Long flightId, UpdateFlightStatusRequest request, String changedBy) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        FlightStatus currentStatus = flight.getStatus();
        FlightStatus targetStatus = request.getTargetStatus();

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new BusinessRuleException("Illegal flight status transition from " + currentStatus + " to " + targetStatus);
        }

        Instant eventTime = request.getActualEventTime() != null ? request.getActualEventTime() : Instant.now();

        if (targetStatus == FlightStatus.DEPARTED) {
            flight.setActualDepartureTime(eventTime);
            // Free the departure gate
            if (flight.getDepartureGate() != null) {
                flight.getDepartureGate().setStatus(GateStatus.AVAILABLE);
            }
        } else if (targetStatus == FlightStatus.LANDED) {
            flight.setActualArrivalTime(eventTime);
        } else if (targetStatus == FlightStatus.BOARDING) {
            // Update turnaround boarding milestone
            turnaroundRepository.findByFlightId(flight.getId()).ifPresent(t -> {
                t.setBoardingCommenced(true);
                turnaroundRepository.save(t);
            });
        }

        flight.setStatus(targetStatus);
        Flight updated = flightRepository.save(flight);

        // Record transition event
        FlightStatusEvent event = new FlightStatusEvent(
                updated, currentStatus, targetStatus, changedBy, request.getRemarks());
        eventRepository.save(event);

        auditService.logAction(
                "DISPATCH_FLIGHT_STATUS",
                "Flight",
                updated.getId().toString(),
                currentStatus.name(),
                targetStatus.name(),
                null,
                null
        );

        return toFlightDto(updated);
    }

    @Override
    @Transactional
    public FlightDto recordFlightDelay(Long flightId, FlightDelayRequest request, String changedBy) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        if (flight.getStatus().isTerminal()) {
            throw new BusinessRuleException("Cannot delay a completed or cancelled flight");
        }

        FlightStatus oldStatus = flight.getStatus();
        flight.setStatus(FlightStatus.DELAYED);
        flight.setDelayMinutes(flight.getDelayMinutes() + request.getDelayMinutes());
        flight.setDelayReason(request.getDelayReason());

        // Shift scheduled times forward by the delay
        flight.setScheduledDepartureTime(flight.getScheduledDepartureTime().plus(request.getDelayMinutes(), ChronoUnit.MINUTES));
        flight.setScheduledArrivalTime(flight.getScheduledArrivalTime().plus(request.getDelayMinutes(), ChronoUnit.MINUTES));

        Flight updated = flightRepository.save(flight);

        // Update turnaround target departure time
        turnaroundRepository.findByFlightId(flight.getId()).ifPresent(t -> {
            t.setTargetDepartureTime(updated.getScheduledDepartureTime());
            t.setTurnaroundNotes("Delayed by " + request.getDelayMinutes() + " mins: " + request.getDelayReason().getDescription());
            turnaroundRepository.save(t);
        });

        // Audit & event logging
        FlightStatusEvent event = new FlightStatusEvent(
                updated, oldStatus, FlightStatus.DELAYED, changedBy,
                "Delay added: " + request.getDelayMinutes() + " min (" + request.getDelayReason() + ") - " + request.getRemarks());
        eventRepository.save(event);

        auditService.logAction(
                "RECORD_FLIGHT_DELAY",
                "Flight",
                updated.getId().toString(),
                null,
                "Recorded delay for " + updated.getFlightNumber() + ": " + request.getDelayMinutes() + " mins (" + request.getDelayReason() + ")",
                null,
                null
        );

        return toFlightDto(updated);
    }

    @Override
    @Transactional
    public FlightDto assignGate(GateAssignmentRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        if (request.getDepartureGateId() != null) {
            Gate gate = gateRepository.findById(request.getDepartureGateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Gate", "id", request.getDepartureGateId()));

            Instant gateStart = flight.getScheduledDepartureTime().minus(GATE_OCCUPANCY_BUFFER);
            Instant gateEnd = flight.getScheduledDepartureTime();

            List<Flight> conflicts = flightRepository.findConflictingFlightsForGate(
                    gate.getId(), gateStart, gateEnd, flight.getId());

            if (!conflicts.isEmpty()) {
                throw new ConflictException("Gate " + gate.getGateNumber() + " is already booked for another flight during this departure interval");
            }

            flight.setDepartureGate(gate);
        }

        if (request.getArrivalGateId() != null) {
            Gate gate = gateRepository.findById(request.getArrivalGateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Gate", "id", request.getArrivalGateId()));
            flight.setArrivalGate(gate);
        }

        Flight saved = flightRepository.save(flight);
        return toFlightDto(saved);
    }

    @Override
    @Transactional
    public FlightDto assignRunway(RunwayAssignmentRequest request) {
        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        if (request.getDepartureRunwayId() != null) {
            Runway runway = runwayRepository.findById(request.getDepartureRunwayId())
                    .orElseThrow(() -> new ResourceNotFoundException("Runway", "id", request.getDepartureRunwayId()));

            if (runway.getStatus() != RunwayStatus.OPERATIONAL) {
                throw new BusinessRuleException("Runway " + runway.getRunwayIdentifier() + " is currently not operational");
            }

            if (maintenanceWindowRepository.hasActiveMaintenance(
                    runway.getId(), flight.getScheduledDepartureTime().minus(15, ChronoUnit.MINUTES), flight.getScheduledDepartureTime().plus(15, ChronoUnit.MINUTES))) {
                throw new ConflictException("Runway " + runway.getRunwayIdentifier() + " is scheduled for maintenance during departure window");
            }

            flight.setDepartureRunway(runway);
        }

        if (request.getArrivalRunwayId() != null) {
            Runway runway = runwayRepository.findById(request.getArrivalRunwayId())
                    .orElseThrow(() -> new ResourceNotFoundException("Runway", "id", request.getArrivalRunwayId()));
            flight.setArrivalRunway(runway);
        }

        Flight saved = flightRepository.save(flight);
        return toFlightDto(saved);
    }

    @Override
    @Transactional
    public FlightDto cancelFlight(Long flightId, String reason, String changedBy) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        if (flight.getStatus() == FlightStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot cancel a completed flight");
        }

        FlightStatus oldStatus = flight.getStatus();
        flight.setStatus(FlightStatus.CANCELLED);
        flight.setCancellationReason(reason);

        // Release gate
        if (flight.getDepartureGate() != null) {
            flight.getDepartureGate().setStatus(GateStatus.AVAILABLE);
        }

        Flight saved = flightRepository.save(flight);

        FlightStatusEvent event = new FlightStatusEvent(
                saved, oldStatus, FlightStatus.CANCELLED, changedBy, "Cancellation reason: " + reason);
        eventRepository.save(event);

        auditService.logAction(
                "CANCEL_FLIGHT",
                "Flight",
                saved.getId().toString(),
                oldStatus.name(),
                "CANCELLED",
                null,
                null
        );

        return toFlightDto(saved);
    }

    private FlightDto toFlightDto(Flight flight) {
        FlightDto dto = new FlightDto();
        dto.setId(flight.getId());
        dto.setFlightNumber(flight.getFlightNumber());
        dto.setAirlineId(flight.getAirline().getId());
        dto.setAirlineName(flight.getAirline().getName());
        dto.setAirlineIata(flight.getAirline().getIataCode());
        dto.setRouteId(flight.getRoute().getId());
        dto.setOriginIata(flight.getRoute().getOriginAirport().getIataCode());
        dto.setOriginCity(flight.getRoute().getOriginAirport().getCity());
        dto.setDestinationIata(flight.getRoute().getDestinationAirport().getIataCode());
        dto.setDestinationCity(flight.getRoute().getDestinationAirport().getCity());
        dto.setAircraftId(flight.getAircraft().getId());
        dto.setAircraftRegistration(flight.getAircraft().getRegistrationNumber());
        dto.setAircraftModel(flight.getAircraft().getModel().getModelName());

        if (flight.getDepartureGate() != null) {
            dto.setDepartureGateId(flight.getDepartureGate().getId());
            dto.setDepartureGateNumber(flight.getDepartureGate().getGateNumber());
        }
        if (flight.getArrivalGate() != null) {
            dto.setArrivalGateId(flight.getArrivalGate().getId());
            dto.setArrivalGateNumber(flight.getArrivalGate().getGateNumber());
        }
        if (flight.getDepartureRunway() != null) {
            dto.setDepartureRunwayId(flight.getDepartureRunway().getId());
            dto.setDepartureRunwayIdentifier(flight.getDepartureRunway().getRunwayIdentifier());
        }
        if (flight.getArrivalRunway() != null) {
            dto.setArrivalRunwayId(flight.getArrivalRunway().getId());
            dto.setArrivalRunwayIdentifier(flight.getArrivalRunway().getRunwayIdentifier());
        }

        dto.setScheduledDepartureTime(flight.getScheduledDepartureTime());
        dto.setScheduledArrivalTime(flight.getScheduledArrivalTime());
        dto.setActualDepartureTime(flight.getActualDepartureTime());
        dto.setActualArrivalTime(flight.getActualArrivalTime());
        dto.setStatus(flight.getStatus());
        dto.setDelayMinutes(flight.getDelayMinutes());
        dto.setDelayReason(flight.getDelayReason());
        dto.setCancellationReason(flight.getCancellationReason());
        dto.setBaseFare(flight.getBaseFare());
        dto.setEconomySeatsAvailable(flight.getEconomySeatsAvailable());
        dto.setBusinessSeatsAvailable(flight.getBusinessSeatsAvailable());
        dto.setFirstClassSeatsAvailable(flight.getFirstClassSeatsAvailable());

        return dto;
    }
}
