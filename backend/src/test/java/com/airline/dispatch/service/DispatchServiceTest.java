package com.airline.dispatch.service;

import com.airline.airport.entity.Airport;
import com.airline.audit.service.AuditService;
import com.airline.dispatch.dto.AviationWeatherReportDto;
import com.airline.dispatch.dto.GenerateOfpRequest;
import com.airline.dispatch.dto.OperationalFlightPlanDto;
import com.airline.dispatch.entity.AviationWeatherReport;
import com.airline.dispatch.entity.OperationalFlightPlan;
import com.airline.dispatch.enums.DispatchStatus;
import com.airline.dispatch.enums.FlightCategory;
import com.airline.dispatch.repository.AviationWeatherReportRepository;
import com.airline.dispatch.repository.FlightWaypointRepository;
import com.airline.dispatch.repository.NotamAdvisoryRepository;
import com.airline.dispatch.repository.OperationalFlightPlanRepository;
import com.airline.dispatch.service.impl.DispatchServiceImpl;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.Route;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DispatchServiceTest {

    @Mock
    private OperationalFlightPlanRepository ofpRepository;
    @Mock
    private FlightWaypointRepository waypointRepository;
    @Mock
    private AviationWeatherReportRepository weatherRepository;
    @Mock
    private NotamAdvisoryRepository notamRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private DispatchService dispatchService;

    private Flight flight;
    private Airport origin;
    private Airport dest;

    @BeforeEach
    void setUp() {
        dispatchService = new DispatchServiceImpl(
                ofpRepository,
                waypointRepository,
                weatherRepository,
                notamRepository,
                flightRepository,
                auditService
        );

        origin = new Airport();
        origin.setId(1L);
        origin.setIataCode("JFK");

        dest = new Airport();
        dest.setId(2L);
        dest.setIataCode("LHR");

        Route route = new Route();
        route.setId(10L);
        route.setOriginAirport(origin);
        route.setDestinationAirport(dest);

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF101");
        flight.setRoute(route);
    }

    @Test
    @DisplayName("Should generate OFP with ICAO Annex 6 compliant fuel calculation")
    void testGenerateOfp() {
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(ofpRepository.save(any(OperationalFlightPlan.class))).thenAnswer(inv -> {
            OperationalFlightPlan p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        // Trip fuel: 24,000 kg.
        // Contingency: 5% = 1,200 kg.
        // Alternate: 1,400 kg.
        // Final Reserve: 1,250 kg.
        // Extra Holding: 500 kg.
        // Block: 24,000 + 1,200 + 1,400 + 1,250 + 500 = 28,350 kg.
        GenerateOfpRequest request = new GenerateOfpRequest(
                100L, "FL370", 45, new BigDecimal("24000.00"), "BOS", 180, new BigDecimal("500.00"));

        OperationalFlightPlanDto ofp = dispatchService.generateOfp(request, "Chief Dispatcher");

        assertNotNull(ofp);
        assertEquals("SF101", ofp.getFlightNumber());
        assertEquals(new BigDecimal("24000.00"), ofp.getTripFuelKg());
        assertEquals(new BigDecimal("1200.00"), ofp.getContingencyFuelKg());
        assertEquals(new BigDecimal("28350.00"), ofp.getBlockFuelKg());
        assertEquals(DispatchStatus.FILED, ofp.getDispatchStatus());
        verify(ofpRepository).save(any(OperationalFlightPlan.class));
    }

    @Test
    @DisplayName("Should electronically sign OFP as Pilot-in-Command")
    void testSignOfpAsCaptain() {
        OperationalFlightPlan ofp = new OperationalFlightPlan(
                flight, "OFP-SF101-01", "FL370", 45,
                new BigDecimal("24000"), new BigDecimal("1200"),
                new BigDecimal("1400"), new BigDecimal("1250"),
                BigDecimal.ZERO, new BigDecimal("27850"), "BOS", 180, "Dispatcher");
        ofp.setId(1L);

        when(ofpRepository.findByFlightId(100L)).thenReturn(Optional.of(ofp));
        when(ofpRepository.save(any(OperationalFlightPlan.class))).thenAnswer(inv -> inv.getArgument(0));

        OperationalFlightPlanDto signed = dispatchService.signOfpAsCaptain(100L, "Capt. John Maverick");

        assertNotNull(signed);
        assertEquals(DispatchStatus.ACCEPTED_BY_CAPTAIN, signed.getDispatchStatus());
        assertEquals("Capt. John Maverick", signed.getCaptainSignature());
    }

    @Test
    @DisplayName("Should retrieve latest decoded METAR weather report")
    void testGetLatestWeather() {
        AviationWeatherReport wx = new AviationWeatherReport(
                "JFK", "METAR", "KJFK 24012KT 10SM FEW040 22/14 A2992",
                FlightCategory.VFR, 240, 12, null,
                new BigDecimal("10.0"), new BigDecimal("1013.2"), 22, 14, Instant.now());
        wx.setId(5L);

        when(weatherRepository.findFirstByAirportIataOrderByObservationTimeDesc("JFK"))
                .thenReturn(Optional.of(wx));

        AviationWeatherReportDto result = dispatchService.getLatestWeather("JFK");

        assertNotNull(result);
        assertEquals("JFK", result.getAirportIata());
        assertEquals(FlightCategory.VFR, result.getFlightCategory());
        assertEquals(240, result.getWindDirectionDegrees());
        assertEquals(12, result.getWindSpeedKnots());
    }
}
