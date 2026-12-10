package com.airline.flight.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.AircraftModel;
import com.airline.aircraft.enums.AircraftStatus;
import com.airline.aircraft.repository.AircraftRepository;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.airline.entity.Airline;
import com.airline.airline.repository.AirlineRepository;
import com.airline.airport.entity.Airport;
import com.airline.airport.entity.Gate;
import com.airline.airport.entity.Runway;
import com.airline.airport.repository.GateRepository;
import com.airline.airport.repository.RunwayMaintenanceWindowRepository;
import com.airline.airport.repository.RunwayRepository;
import com.airline.audit.service.AuditService;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.flight.dto.CreateFlightRequest;
import com.airline.flight.dto.FlightDelayRequest;
import com.airline.flight.dto.FlightDto;
import com.airline.flight.dto.UpdateFlightStatusRequest;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.Route;
import com.airline.flight.enums.DelayReason;
import com.airline.flight.enums.FlightStatus;
import com.airline.flight.repository.FlightRepository;
import com.airline.flight.repository.FlightStatusEventRepository;
import com.airline.flight.repository.FlightTurnaroundRepository;
import com.airline.flight.repository.RouteRepository;
import com.airline.flight.service.impl.FlightOperationsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightOperationsServiceTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private RouteRepository routeRepository;
    @Mock
    private AirlineRepository airlineRepository;
    @Mock
    private AircraftRepository aircraftRepository;
    @Mock
    private GateRepository gateRepository;
    @Mock
    private RunwayRepository runwayRepository;
    @Mock
    private RunwayMaintenanceWindowRepository maintenanceWindowRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private FlightStatusEventRepository eventRepository;
    @Mock
    private FlightTurnaroundRepository turnaroundRepository;
    @Mock
    private AuditService auditService;

    private FlightOperationsService flightService;

    private Airline testAirline;
    private Route testRoute;
    private Aircraft testAircraft;

    @BeforeEach
    void setUp() {
        flightService = new FlightOperationsServiceImpl(
                flightRepository,
                routeRepository,
                airlineRepository,
                aircraftRepository,
                gateRepository,
                runwayRepository,
                maintenanceWindowRepository,
                seatRepository,
                eventRepository,
                turnaroundRepository,
                auditService
        );

        testAirline = new Airline("SkyFlow", "SF", "SKF", "SKYFLOW", "US", null);
        testAirline.setId(1L);

        Airport jfk = new Airport();
        jfk.setId(10L);
        jfk.setIataCode("JFK");

        Airport lhr = new Airport();
        lhr.setId(20L);
        lhr.setIataCode("LHR");

        testRoute = new Route(testAirline, jfk, lhr, 5500, 420);
        testRoute.setId(100L);

        AircraftModel model = new AircraftModel("Boeing 787-9", "Boeing", 290, 14000, 900);
        testAircraft = new Aircraft();
        testAircraft.setId(5L);
        testAircraft.setRegistrationNumber("N789SF");
        testAircraft.setModel(model);
        testAircraft.setStatus(AircraftStatus.AVAILABLE);
    }

    @Test
    @DisplayName("Should successfully schedule a flight without conflicts")
    void testScheduleFlight_Success() {
        Instant dep = Instant.now().plus(2, ChronoUnit.DAYS);
        Instant arr = dep.plus(7, ChronoUnit.HOURS);

        CreateFlightRequest request = new CreateFlightRequest(
                "SF101", 1L, 100L, 5L, dep, arr, new BigDecimal("499.00"));

        when(flightRepository.existsByFlightNumberAndScheduledDepartureTime("SF101", dep)).thenReturn(false);
        when(airlineRepository.findById(1L)).thenReturn(Optional.of(testAirline));
        when(routeRepository.findById(100L)).thenReturn(Optional.of(testRoute));
        when(aircraftRepository.findById(5L)).thenReturn(Optional.of(testAircraft));
        when(flightRepository.findConflictingFlightsForAircraft(eq(5L), any(), any(), eq(null)))
                .thenReturn(Collections.emptyList());
        when(seatRepository.findByAircraftIdAndCabinClass(eq(5L), any())).thenReturn(Collections.emptyList());

        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> {
            Flight f = inv.getArgument(0);
            f.setId(1000L);
            return f;
        });

        FlightDto result = flightService.scheduleFlight(request);

        assertNotNull(result);
        assertEquals("SF101", result.getFlightNumber());
        assertEquals("JFK", result.getOriginIata());
        assertEquals("LHR", result.getDestinationIata());
        assertEquals(FlightStatus.SCHEDULED, result.getStatus());
    }

    @Test
    @DisplayName("Should prevent aircraft scheduling conflict with overlapping flight")
    void testScheduleFlight_AircraftOverlapConflict() {
        Instant dep = Instant.now().plus(2, ChronoUnit.DAYS);
        Instant arr = dep.plus(7, ChronoUnit.HOURS);

        CreateFlightRequest request = new CreateFlightRequest(
                "SF102", 1L, 100L, 5L, dep, arr, new BigDecimal("499.00"));

        when(flightRepository.existsByFlightNumberAndScheduledDepartureTime("SF102", dep)).thenReturn(false);
        when(airlineRepository.findById(1L)).thenReturn(Optional.of(testAirline));
        when(routeRepository.findById(100L)).thenReturn(Optional.of(testRoute));
        when(aircraftRepository.findById(5L)).thenReturn(Optional.of(testAircraft));

        Flight existingFlight = new Flight();
        existingFlight.setFlightNumber("SF101");
        when(flightRepository.findConflictingFlightsForAircraft(eq(5L), any(), any(), eq(null)))
                .thenReturn(List.of(existingFlight));

        assertThrows(ConflictException.class, () -> flightService.scheduleFlight(request));
    }

    @Test
    @DisplayName("Should enforce state machine transition from SCHEDULED to BOARDING, then DEPARTED")
    void testFlightStateMachineTransitions() {
        Flight flight = new Flight("SF101", testAirline, testRoute, testAircraft,
                Instant.now(), Instant.now().plus(7, ChronoUnit.HOURS), new BigDecimal("500.00"));
        flight.setId(1000L);
        flight.setStatus(FlightStatus.SCHEDULED);

        when(flightRepository.findById(1000L)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> inv.getArgument(0));

        // 1. Transition SCHEDULED -> BOARDING: Valid
        UpdateFlightStatusRequest req1 = new UpdateFlightStatusRequest(FlightStatus.BOARDING, null, "Gate open");
        FlightDto res1 = flightService.updateFlightStatus(1000L, req1, "AGENT_SMITH");
        assertEquals(FlightStatus.BOARDING, res1.getStatus());

        // 2. Transition BOARDING -> DEPARTED: Valid
        UpdateFlightStatusRequest req2 = new UpdateFlightStatusRequest(FlightStatus.DEPARTED, null, "Pushed back");
        FlightDto res2 = flightService.updateFlightStatus(1000L, req2, "AGENT_SMITH");
        assertEquals(FlightStatus.DEPARTED, res2.getStatus());

        // 3. Illegal transition DEPARTED -> BOARDING: Invalid
        UpdateFlightStatusRequest req3 = new UpdateFlightStatusRequest(FlightStatus.BOARDING, null, "Back to gate");
        assertThrows(BusinessRuleException.class, () -> flightService.updateFlightStatus(1000L, req3, "AGENT_SMITH"));
    }

    @Test
    @DisplayName("Should record flight delay with reason code and shift schedules")
    void testRecordFlightDelay() {
        Instant originalDep = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant originalArr = originalDep.plus(5, ChronoUnit.HOURS);

        Flight flight = new Flight("SF101", testAirline, testRoute, testAircraft,
                originalDep, originalArr, new BigDecimal("500.00"));
        flight.setId(1000L);

        when(flightRepository.findById(1000L)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> inv.getArgument(0));

        FlightDelayRequest request = new FlightDelayRequest(45, DelayReason.WEATHER, "Thunderstorms over Atlantic");
        FlightDto result = flightService.recordFlightDelay(1000L, request, "OPS_DISPATCHER");

        assertNotNull(result);
        assertEquals(FlightStatus.DELAYED, result.getStatus());
        assertEquals(45, result.getDelayMinutes());
        assertEquals(DelayReason.WEATHER, result.getDelayReason());
        assertTrue(result.getScheduledDepartureTime().isAfter(originalDep));
    }
}
