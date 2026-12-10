package com.airline.airport.service;

import com.airline.airport.dto.AirportDto;
import com.airline.airport.dto.CreateAirportRequest;
import com.airline.airport.dto.RunwayMaintenanceRequest;
import com.airline.airport.entity.Airport;
import com.airline.airport.entity.Runway;
import com.airline.airport.entity.RunwayMaintenanceWindow;
import com.airline.airport.enums.RunwayStatus;
import com.airline.airport.repository.AirportRepository;
import com.airline.airport.repository.GateRepository;
import com.airline.airport.repository.RunwayMaintenanceWindowRepository;
import com.airline.airport.repository.RunwayRepository;
import com.airline.airport.repository.TerminalRepository;
import com.airline.airport.service.impl.AirportServiceImpl;
import com.airline.audit.service.AuditService;
import com.airline.exception.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AirportServiceTest {

    @Mock
    private AirportRepository airportRepository;
    @Mock
    private TerminalRepository terminalRepository;
    @Mock
    private GateRepository gateRepository;
    @Mock
    private RunwayRepository runwayRepository;
    @Mock
    private RunwayMaintenanceWindowRepository maintenanceWindowRepository;
    @Mock
    private AuditService auditService;

    private AirportService airportService;

    @BeforeEach
    void setUp() {
        airportService = new AirportServiceImpl(
                airportRepository,
                terminalRepository,
                gateRepository,
                runwayRepository,
                maintenanceWindowRepository,
                auditService
        );
    }

    @Test
    @DisplayName("Should successfully create a new airport")
    void testCreateAirport_Success() {
        CreateAirportRequest request = new CreateAirportRequest(
                "John F. Kennedy International", "JFK", "KJFK", "New York",
                "United States", "America/New_York", new BigDecimal("40.6413"), new BigDecimal("-73.7781")
        );

        when(airportRepository.existsByIataCode("JFK")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("KJFK")).thenReturn(false);
        when(airportRepository.save(any(Airport.class))).thenAnswer(invocation -> {
            Airport a = invocation.getArgument(0);
            a.setId(1L);
            return a;
        });

        AirportDto result = airportService.createAirport(request);

        assertNotNull(result);
        assertEquals("JFK", result.getIataCode());
        assertEquals("KJFK", result.getIcaoCode());
        assertEquals("New York", result.getCity());
    }

    @Test
    @DisplayName("Should reject airport registration with duplicate IATA code")
    void testCreateAirport_DuplicateIata() {
        CreateAirportRequest request = new CreateAirportRequest(
                "Duplicate Airport", "JFK", "KXYZ", "New York",
                "United States", "America/New_York", null, null
        );

        when(airportRepository.existsByIataCode("JFK")).thenReturn(true);

        assertThrows(ConflictException.class, () -> airportService.createAirport(request));
    }

    @Test
    @DisplayName("Should detect runway maintenance overlap conflict")
    void testScheduleRunwayMaintenance_OverlapConflict() {
        Runway runway = new Runway();
        runway.setId(5L);
        runway.setRunwayIdentifier("04L/22R");

        Instant start = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant end = start.plus(4, ChronoUnit.HOURS);

        RunwayMaintenanceRequest request = new RunwayMaintenanceRequest(5L, start, end, "Resurfacing");

        when(runwayRepository.findById(5L)).thenReturn(Optional.of(runway));
        when(maintenanceWindowRepository.findConflictingWindows(5L, start, end))
                .thenReturn(List.of(new RunwayMaintenanceWindow()));

        assertThrows(ConflictException.class, () -> airportService.scheduleRunwayMaintenance(request));
    }

    @Test
    @DisplayName("Should verify runway availability considering operational status and maintenance windows")
    void testIsRunwayAvailable() {
        Runway runway = new Runway();
        runway.setId(2L);
        runway.setStatus(RunwayStatus.OPERATIONAL);

        Instant start = Instant.now();
        Instant end = start.plus(1, ChronoUnit.HOURS);

        when(runwayRepository.findById(2L)).thenReturn(Optional.of(runway));
        when(maintenanceWindowRepository.hasActiveMaintenance(2L, start, end)).thenReturn(false);

        boolean available = airportService.isRunwayAvailable(2L, start, end);
        assertTrue(available);

        // Test unavailable when in maintenance window
        when(maintenanceWindowRepository.hasActiveMaintenance(2L, start, end)).thenReturn(true);
        boolean unavailable = airportService.isRunwayAvailable(2L, start, end);
        assertFalse(unavailable);
    }
}
