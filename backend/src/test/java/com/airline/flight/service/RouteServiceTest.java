package com.airline.flight.service;

import com.airline.airline.entity.Airline;
import com.airline.airline.repository.AirlineRepository;
import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.flight.dto.CreateRouteRequest;
import com.airline.flight.dto.RouteDto;
import com.airline.flight.entity.Route;
import com.airline.flight.repository.RouteRepository;
import com.airline.flight.service.impl.RouteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private RouteRepository routeRepository;
    @Mock
    private AirlineRepository airlineRepository;
    @Mock
    private AirportRepository airportRepository;
    @Mock
    private AuditService auditService;

    private RouteService routeService;

    @BeforeEach
    void setUp() {
        routeService = new RouteServiceImpl(routeRepository, airlineRepository, airportRepository, auditService);
    }

    @Test
    @DisplayName("Should successfully create a new route between two airports")
    void testCreateRoute_Success() {
        Airline airline = new Airline("SkyFlow", "SF", "SKF", "SKYFLOW", "US", null);
        airline.setId(1L);

        Airport origin = new Airport();
        origin.setId(10L);
        origin.setIataCode("JFK");

        Airport dest = new Airport();
        dest.setId(20L);
        dest.setIataCode("LHR");

        CreateRouteRequest request = new CreateRouteRequest(1L, 10L, 20L, 5500, 420);

        when(airlineRepository.findById(1L)).thenReturn(Optional.of(airline));
        when(airportRepository.findById(10L)).thenReturn(Optional.of(origin));
        when(airportRepository.findById(20L)).thenReturn(Optional.of(dest));
        when(routeRepository.existsByAirlineIdAndOriginAirportIdAndDestinationAirportId(1L, 10L, 20L)).thenReturn(false);
        when(routeRepository.save(any(Route.class))).thenAnswer(inv -> {
            Route r = inv.getArgument(0);
            r.setId(50L);
            return r;
        });

        RouteDto result = routeService.createRoute(request);

        assertNotNull(result);
        assertEquals("JFK", result.getOriginIata());
        assertEquals("LHR", result.getDestinationIata());
        assertEquals(5500, result.getDistanceKm());
    }

    @Test
    @DisplayName("Should reject route creation when origin and destination are identical")
    void testCreateRoute_SameAirportRejected() {
        CreateRouteRequest request = new CreateRouteRequest(1L, 10L, 10L, 500, 60);

        assertThrows(BusinessRuleException.class, () -> routeService.createRoute(request));
    }

    @Test
    @DisplayName("Should reject duplicate route for the same airline")
    void testCreateRoute_DuplicateRouteRejected() {
        Airline airline = new Airline("SkyFlow", "SF", "SKF", "SKYFLOW", "US", null);
        airline.setId(1L);

        Airport origin = new Airport();
        origin.setId(10L);
        Airport dest = new Airport();
        dest.setId(20L);

        CreateRouteRequest request = new CreateRouteRequest(1L, 10L, 20L, 5500, 420);

        when(airlineRepository.findById(1L)).thenReturn(Optional.of(airline));
        when(airportRepository.findById(10L)).thenReturn(Optional.of(origin));
        when(airportRepository.findById(20L)).thenReturn(Optional.of(dest));
        when(routeRepository.existsByAirlineIdAndOriginAirportIdAndDestinationAirportId(1L, 10L, 20L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> routeService.createRoute(request));
    }
}
