package com.airline.aircraft.service;

import com.airline.aircraft.dto.AircraftDto;
import com.airline.aircraft.dto.CreateAircraftRequest;
import com.airline.aircraft.dto.SeatDto;
import com.airline.aircraft.dto.SeatLayoutGenerationRequest;
import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.AircraftModel;
import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.AircraftStatus;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.repository.AircraftModelRepository;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.aircraft.service.impl.AircraftServiceImpl;
import com.airline.airline.entity.Airline;
import com.airline.airline.repository.AirlineRepository;
import com.airline.audit.service.AuditService;
import com.airline.exception.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AircraftServiceTest {

    @Mock
    private AircraftRepository aircraftRepository;
    @Mock
    private AircraftModelRepository modelRepository;
    @Mock
    private AirlineRepository airlineRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private AuditService auditService;

    private AircraftService aircraftService;

    @BeforeEach
    void setUp() {
        aircraftService = new AircraftServiceImpl(
                aircraftRepository,
                modelRepository,
                airlineRepository,
                seatRepository,
                auditService
        );
    }

    @Test
    @DisplayName("Should successfully register a new aircraft in carrier fleet")
    void testCreateAircraft_Success() {
        CreateAircraftRequest request = new CreateAircraftRequest(
                1L, 2L, "N789SF", AircraftStatus.AVAILABLE, LocalDate.of(2022, 5, 10)
        );

        Airline airline = new Airline("SkyFlow", "SF", "SKF", "SKYFLOW", "US", null);
        airline.setId(1L);

        AircraftModel model = new AircraftModel("Boeing 787-9", "Boeing", 290, 14000, 900);
        model.setId(2L);

        when(aircraftRepository.existsByRegistrationNumber("N789SF")).thenReturn(false);
        when(airlineRepository.findById(1L)).thenReturn(Optional.of(airline));
        when(modelRepository.findById(2L)).thenReturn(Optional.of(model));
        when(aircraftRepository.save(any(Aircraft.class))).thenAnswer(inv -> {
            Aircraft a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        AircraftDto result = aircraftService.createAircraft(request);

        assertNotNull(result);
        assertEquals("N789SF", result.getRegistrationNumber());
        assertEquals("Boeing 787-9", result.getModelName());
    }

    @Test
    @DisplayName("Should reject duplicate aircraft registration number")
    void testCreateAircraft_DuplicateRegistration() {
        CreateAircraftRequest request = new CreateAircraftRequest(
                1L, 2L, "N789SF", AircraftStatus.AVAILABLE, LocalDate.now()
        );

        when(aircraftRepository.existsByRegistrationNumber("N789SF")).thenReturn(true);

        assertThrows(ConflictException.class, () -> aircraftService.createAircraft(request));
    }

    @Test
    @DisplayName("Should automatically generate multi-class cabin seat layout")
    void testGenerateSeatLayout() {
        Aircraft aircraft = new Aircraft();
        aircraft.setId(7L);

        SeatLayoutGenerationRequest request = new SeatLayoutGenerationRequest(
                7L, 1, 1, 1, 2 // 1 first class row (4), 1 biz row (6), 1 prem econ row (7), 2 econ rows (18) = 35 seats
        );

        when(aircraftRepository.findById(7L)).thenReturn(Optional.of(aircraft));
        when(seatRepository.existsByAircraftIdAndSeatNumber(eq(7L), any())).thenReturn(false);
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> {
            Seat s = inv.getArgument(0);
            s.setId(100L);
            return s;
        });

        List<SeatDto> seats = aircraftService.generateSeatLayout(request);

        assertNotNull(seats);
        assertEquals(35, seats.size());

        // First row must be First Class
        assertTrue(seats.stream().anyMatch(s -> s.getSeatNumber().equals("1A") && s.getCabinClass() == CabinClass.FIRST));
        // Economy seats must exist
        assertTrue(seats.stream().anyMatch(s -> s.getCabinClass() == CabinClass.ECONOMY));
    }

    @Test
    @DisplayName("Should forbid flight assignment if aircraft is in MAINTENANCE or GROUNDED")
    void testIsAircraftAvailableForFlight() {
        Aircraft availableAircraft = new Aircraft();
        availableAircraft.setId(1L);
        availableAircraft.setStatus(AircraftStatus.AVAILABLE);

        Aircraft maintAircraft = new Aircraft();
        maintAircraft.setId(2L);
        maintAircraft.setStatus(AircraftStatus.MAINTENANCE);

        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(availableAircraft));
        when(aircraftRepository.findById(2L)).thenReturn(Optional.of(maintAircraft));

        assertTrue(aircraftService.isAircraftAvailableForFlight(1L));
        assertFalse(aircraftService.isAircraftAvailableForFlight(2L));
    }
}
