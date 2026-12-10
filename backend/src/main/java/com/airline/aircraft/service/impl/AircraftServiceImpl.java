package com.airline.aircraft.service.impl;

import com.airline.aircraft.dto.AircraftDto;
import com.airline.aircraft.dto.AircraftModelDto;
import com.airline.aircraft.dto.CreateAircraftModelRequest;
import com.airline.aircraft.dto.CreateAircraftRequest;
import com.airline.aircraft.dto.SeatDto;
import com.airline.aircraft.dto.SeatLayoutGenerationRequest;
import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.AircraftModel;
import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.AircraftStatus;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;
import com.airline.aircraft.repository.AircraftModelRepository;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.airline.entity.Airline;
import com.airline.airline.repository.AirlineRepository;
import com.airline.aircraft.service.AircraftService;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AircraftServiceImpl implements AircraftService {

    private final AircraftRepository aircraftRepository;
    private final AircraftModelRepository modelRepository;
    private final AirlineRepository airlineRepository;
    private final SeatRepository seatRepository;
    private final AuditService auditService;

    public AircraftServiceImpl(
            AircraftRepository aircraftRepository,
            AircraftModelRepository modelRepository,
            AirlineRepository airlineRepository,
            SeatRepository seatRepository,
            AuditService auditService) {
        this.aircraftRepository = aircraftRepository;
        this.modelRepository = modelRepository;
        this.airlineRepository = airlineRepository;
        this.seatRepository = seatRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AircraftDto> getAllAircraft(Pageable pageable) {
        Page<AircraftDto> page = aircraftRepository.findAll(pageable).map(this::toAircraftDto);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AircraftDto> getAircraftByAirline(Long airlineId) {
        return aircraftRepository.findByAirlineId(airlineId).stream()
                .map(this::toAircraftDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AircraftDto getAircraftById(Long id) {
        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", id));
        return toAircraftDto(aircraft);
    }

    @Override
    @Transactional(readOnly = true)
    public AircraftDto getAircraftByRegistration(String registrationNumber) {
        Aircraft aircraft = aircraftRepository.findByRegistrationNumber(registrationNumber.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "registrationNumber", registrationNumber));
        return toAircraftDto(aircraft);
    }

    @Override
    @Transactional
    public AircraftDto createAircraft(CreateAircraftRequest request) {
        String reg = request.getRegistrationNumber().toUpperCase().trim();

        if (aircraftRepository.existsByRegistrationNumber(reg)) {
            throw new ConflictException("Aircraft with registration number " + reg + " is already in the registry");
        }

        Airline airline = airlineRepository.findById(request.getAirlineId())
                .orElseThrow(() -> new ResourceNotFoundException("Airline", "id", request.getAirlineId()));
        AircraftModel model = modelRepository.findById(request.getModelId())
                .orElseThrow(() -> new ResourceNotFoundException("AircraftModel", "id", request.getModelId()));

        Aircraft aircraft = new Aircraft(airline, model, reg, request.getStatus(), request.getManufactureDate());
        Aircraft saved = aircraftRepository.save(aircraft);

        auditService.logAction(
                "REGISTER_AIRCRAFT",
                "Aircraft",
                saved.getId().toString(),
                null,
                "Registered airframe " + saved.getRegistrationNumber() + " (" + model.getModelName() + ") for " + airline.getName(),
                null,
                null
        );

        return toAircraftDto(saved);
    }

    @Override
    @Transactional
    public AircraftDto updateAircraftStatus(Long id, AircraftStatus status) {
        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", id));

        AircraftStatus oldStatus = aircraft.getStatus();
        aircraft.setStatus(status);
        Aircraft updated = aircraftRepository.save(aircraft);

        auditService.logAction(
                "UPDATE_AIRCRAFT_STATUS",
                "Aircraft",
                updated.getId().toString(),
                oldStatus.name(),
                status.name(),
                null,
                null
        );

        return toAircraftDto(updated);
    }

    @Override
    @Transactional
    public AircraftModelDto createModel(CreateAircraftModelRequest request) {
        String modelName = request.getModelName().trim();
        if (modelRepository.existsByModelName(modelName)) {
            throw new ConflictException("Aircraft model '" + modelName + "' already exists");
        }

        AircraftModel model = new AircraftModel(
                modelName,
                request.getManufacturer().trim(),
                request.getSeatingCapacity(),
                request.getMaxRangeKm(),
                request.getCruisingSpeedKmh()
        );

        AircraftModel saved = modelRepository.save(model);
        return toModelDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AircraftModelDto> getAllModels() {
        return modelRepository.findAll().stream()
                .map(this::toModelDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatDto> getSeatsByAircraft(Long aircraftId) {
        return seatRepository.findByAircraftId(aircraftId).stream()
                .map(this::toSeatDto)
                .toList();
    }

    @Override
    @Transactional
    public List<SeatDto> generateSeatLayout(SeatLayoutGenerationRequest request) {
        Aircraft aircraft = aircraftRepository.findById(request.getAircraftId())
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", request.getAircraftId()));

        List<Seat> newSeats = new ArrayList<>();
        int currentRow = 1;

        // 1. First Class Rows (1-2-1 layout: A, D, G, K)
        for (int i = 0; i < request.getFirstClassRows(); i++) {
            newSeats.add(new Seat(aircraft, currentRow + "A", CabinClass.FIRST, SeatType.WINDOW));
            newSeats.add(new Seat(aircraft, currentRow + "D", CabinClass.FIRST, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "G", CabinClass.FIRST, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "K", CabinClass.FIRST, SeatType.WINDOW));
            currentRow++;
        }

        // 2. Business Class Rows (2-2-2 layout: A, C, D, G, H, K)
        for (int i = 0; i < request.getBusinessRows(); i++) {
            newSeats.add(new Seat(aircraft, currentRow + "A", CabinClass.BUSINESS, SeatType.WINDOW));
            newSeats.add(new Seat(aircraft, currentRow + "C", CabinClass.BUSINESS, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "D", CabinClass.BUSINESS, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "G", CabinClass.BUSINESS, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "H", CabinClass.BUSINESS, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "K", CabinClass.BUSINESS, SeatType.WINDOW));
            currentRow++;
        }

        // 3. Premium Economy Rows (2-3-2 layout: A, C, D, E, F, H, K)
        for (int i = 0; i < request.getPremiumEconomyRows(); i++) {
            newSeats.add(new Seat(aircraft, currentRow + "A", CabinClass.PREMIUM_ECONOMY, SeatType.WINDOW));
            newSeats.add(new Seat(aircraft, currentRow + "C", CabinClass.PREMIUM_ECONOMY, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "D", CabinClass.PREMIUM_ECONOMY, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "E", CabinClass.PREMIUM_ECONOMY, SeatType.MIDDLE));
            newSeats.add(new Seat(aircraft, currentRow + "F", CabinClass.PREMIUM_ECONOMY, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "H", CabinClass.PREMIUM_ECONOMY, SeatType.AISLE));
            newSeats.add(new Seat(aircraft, currentRow + "K", CabinClass.PREMIUM_ECONOMY, SeatType.WINDOW));
            currentRow++;
        }

        // 4. Economy Rows (3-3-3 layout: A, B, C, D, E, F, G, H, K)
        int exitRowOffset = request.getEconomyRows() / 2;
        for (int i = 0; i < request.getEconomyRows(); i++) {
            boolean isExitRow = (i == exitRowOffset);
            SeatType defaultWindow = isExitRow ? SeatType.EMERGENCY_EXIT : SeatType.WINDOW;
            SeatType defaultMiddle = isExitRow ? SeatType.EMERGENCY_EXIT : SeatType.MIDDLE;
            SeatType defaultAisle = isExitRow ? SeatType.EMERGENCY_EXIT : SeatType.AISLE;

            newSeats.add(new Seat(aircraft, currentRow + "A", CabinClass.ECONOMY, defaultWindow));
            newSeats.add(new Seat(aircraft, currentRow + "B", CabinClass.ECONOMY, defaultMiddle));
            newSeats.add(new Seat(aircraft, currentRow + "C", CabinClass.ECONOMY, defaultAisle));
            newSeats.add(new Seat(aircraft, currentRow + "D", CabinClass.ECONOMY, defaultAisle));
            newSeats.add(new Seat(aircraft, currentRow + "E", CabinClass.ECONOMY, defaultMiddle));
            newSeats.add(new Seat(aircraft, currentRow + "F", CabinClass.ECONOMY, defaultAisle));
            newSeats.add(new Seat(aircraft, currentRow + "G", CabinClass.ECONOMY, defaultAisle));
            newSeats.add(new Seat(aircraft, currentRow + "H", CabinClass.ECONOMY, defaultMiddle));
            newSeats.add(new Seat(aircraft, currentRow + "K", CabinClass.ECONOMY, defaultWindow));
            currentRow++;
        }

        // Persist seats that do not already exist
        List<Seat> savedList = new ArrayList<>();
        for (Seat seat : newSeats) {
            if (!seatRepository.existsByAircraftIdAndSeatNumber(aircraft.getId(), seat.getSeatNumber())) {
                savedList.add(seatRepository.save(seat));
            }
        }

        return savedList.stream().map(this::toSeatDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAircraftAvailableForFlight(Long aircraftId) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft", "id", aircraftId));

        return aircraft.getStatus().isFlightEligible();
    }

    private AircraftDto toAircraftDto(Aircraft aircraft) {
        int seatCount = aircraft.getSeats() != null ? aircraft.getSeats().size() : 0;

        return new AircraftDto(
                aircraft.getId(),
                aircraft.getAirline().getId(),
                aircraft.getAirline().getName(),
                aircraft.getAirline().getIataCode(),
                aircraft.getModel().getId(),
                aircraft.getModel().getModelName(),
                aircraft.getModel().getSeatingCapacity(),
                aircraft.getRegistrationNumber(),
                aircraft.getStatus(),
                aircraft.getManufactureDate(),
                aircraft.getTotalFlightHours(),
                seatCount
        );
    }

    private AircraftModelDto toModelDto(AircraftModel model) {
        return new AircraftModelDto(
                model.getId(),
                model.getModelName(),
                model.getManufacturer(),
                model.getSeatingCapacity(),
                model.getMaxRangeKm(),
                model.getCruisingSpeedKmh()
        );
    }

    private SeatDto toSeatDto(Seat seat) {
        return new SeatDto(
                seat.getId(),
                seat.getAircraft().getId(),
                seat.getSeatNumber(),
                seat.getCabinClass(),
                seat.getSeatType(),
                seat.isActive()
        );
    }
}
