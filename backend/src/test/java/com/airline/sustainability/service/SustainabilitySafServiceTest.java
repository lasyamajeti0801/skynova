package com.airline.sustainability.service;

import com.airline.airport.entity.Airport;
import com.airline.audit.service.AuditService;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.Route;
import com.airline.flight.repository.FlightRepository;
import com.airline.sustainability.dto.CarbonOffsetProjectDto;
import com.airline.sustainability.dto.FlightEmissionsCorsiaRecordDto;
import com.airline.sustainability.dto.RecordFlightEmissionsRequest;
import com.airline.sustainability.entity.CarbonOffsetProject;
import com.airline.sustainability.entity.FlightEmissionsCorsiaRecord;
import com.airline.sustainability.enums.CorsiaComplianceStatus;
import com.airline.sustainability.enums.OffsetProjectType;
import com.airline.sustainability.repository.CarbonOffsetProjectRepository;
import com.airline.sustainability.repository.FlightEmissionsCorsiaRecordRepository;
import com.airline.sustainability.repository.SafFuelDepotRepository;
import com.airline.sustainability.service.impl.SustainabilitySafServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SustainabilitySafServiceTest {

    @Mock
    private SafFuelDepotRepository depotRepository;
    @Mock
    private FlightEmissionsCorsiaRecordRepository emissionsRepository;
    @Mock
    private CarbonOffsetProjectRepository offsetRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private SustainabilitySafService sustainabilityService;

    private Flight flight;
    private Airport origin;
    private Airport destination;
    private Route route;

    @BeforeEach
    void setUp() {
        sustainabilityService = new SustainabilitySafServiceImpl(
                depotRepository,
                emissionsRepository,
                offsetRepository,
                flightRepository,
                auditService
        );

        origin = new Airport();
        origin.setId(1L);
        origin.setIataCode("JFK");

        destination = new Airport();
        destination.setId(2L);
        destination.setIataCode("LHR");

        route = new Route();
        route.setOriginAirport(origin);
        route.setDestinationAirport(destination);

        flight = new Flight();
        flight.setId(5L);
        flight.setFlightNumber("SK-101");
        flight.setRoute(route);
    }

    @Test
    @DisplayName("Should calculate gross and net CO2 with SAF emissions reduction")
    void testRecordFlightEmissions() {
        when(flightRepository.findById(5L)).thenReturn(Optional.of(flight));
        when(emissionsRepository.findByFlightId(5L)).thenReturn(Optional.empty());
        when(emissionsRepository.save(any(FlightEmissionsCorsiaRecord.class))).thenAnswer(inv -> {
            FlightEmissionsCorsiaRecord r = inv.getArgument(0);
            r.setId(50L);
            return r;
        });

        // 10,000 kg total fuel, 3,000 kg SAF (30% blend)
        RecordFlightEmissionsRequest request = new RecordFlightEmissionsRequest(
                5L, new BigDecimal("10000.00"), new BigDecimal("3000.00"));

        FlightEmissionsCorsiaRecordDto result = sustainabilityService.recordFlightEmissions(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("31.600"), result.getGrossCo2MetricTons());
        // Net CO2 must be less than gross CO2 due to SAF reduction
        assertTrue(result.getNetCo2MetricTons().compareTo(result.getGrossCo2MetricTons()) < 0);
        assertEquals(new BigDecimal("30.0"), result.getSafPercentage());
        assertEquals(CorsiaComplianceStatus.COMPLIANT, result.getCorsiaComplianceStatus());
        verify(emissionsRepository).save(any(FlightEmissionsCorsiaRecord.class));
    }

    @Test
    @DisplayName("Should retrieve active certified carbon offset projects")
    void testGetActiveOffsetProjects() {
        CarbonOffsetProject project = new CarbonOffsetProject(
                "Amazon Reforestation", OffsetProjectType.REFORESTATION,
                "VERRA_VCS", new BigDecimal("16.50"), true);
        project.setId(1L);

        when(offsetRepository.findByIsActiveTrue()).thenReturn(List.of(project));

        List<CarbonOffsetProjectDto> projects = sustainabilityService.getActiveOffsetProjects();

        assertNotNull(projects);
        assertEquals(1, projects.size());
        assertEquals("Amazon Reforestation", projects.get(0).getProjectName());
    }
}
