package com.airline.atc.service;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.atc.dto.AcdmMilestoneDto;
import com.airline.atc.dto.ApronMovementClearanceDto;
import com.airline.atc.dto.GroundMovementRadarDto;
import com.airline.atc.dto.IssueClearanceRequest;
import com.airline.atc.dto.UpdateAcdmRequest;
import com.airline.atc.entity.AcdmMilestone;
import com.airline.atc.entity.AirportTaxiwayNode;
import com.airline.atc.entity.ApronMovementClearance;
import com.airline.atc.enums.ClearanceType;
import com.airline.atc.enums.TaxiwayNodeType;
import com.airline.atc.repository.AcdmMilestoneRepository;
import com.airline.atc.repository.AirportSlotAllocationRepository;
import com.airline.atc.repository.AirportTaxiwayNodeRepository;
import com.airline.atc.repository.ApronMovementClearanceRepository;
import com.airline.atc.service.impl.AtcGroundServiceImpl;
import com.airline.audit.service.AuditService;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtcGroundServiceTest {

    @Mock
    private AirportTaxiwayNodeRepository nodeRepository;
    @Mock
    private ApronMovementClearanceRepository clearanceRepository;
    @Mock
    private AcdmMilestoneRepository acdmRepository;
    @Mock
    private AirportSlotAllocationRepository slotRepository;
    @Mock
    private AirportRepository airportRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private AtcGroundService atcGroundService;

    private Airport airport;
    private Flight flight;

    @BeforeEach
    void setUp() {
        atcGroundService = new AtcGroundServiceImpl(
                nodeRepository,
                clearanceRepository,
                acdmRepository,
                slotRepository,
                airportRepository,
                flightRepository,
                auditService
        );

        airport = new Airport();
        airport.setId(1L);
        airport.setIataCode("JFK");
        airport.setName("John F. Kennedy International");

        flight = new Flight();
        flight.setId(50L);
        flight.setFlightNumber("SF101");
        flight.setScheduledDepartureTime(Instant.now().plusSeconds(3600));
    }

    @Test
    @DisplayName("Should retrieve ground radar with taxiway nodes and active movement count")
    void testGetGroundRadar() {
        AirportTaxiwayNode node = new AirportTaxiwayNode(
                airport, "TWY-A", TaxiwayNodeType.APRON_INTERSECTION,
                new BigDecimal("40.64"), new BigDecimal("-73.78"), "HOLD-1", new BigDecimal("80"));
        node.setId(10L);

        when(airportRepository.findById(1L)).thenReturn(Optional.of(airport));
        when(nodeRepository.findByAirportId(1L)).thenReturn(List.of(node));
        when(clearanceRepository.findAll()).thenReturn(List.of());

        GroundMovementRadarDto radar = atcGroundService.getGroundRadar(1L);

        assertNotNull(radar);
        assertEquals("JFK", radar.getAirportIata());
        assertEquals(1, radar.getSurfaceNodes().size());
        assertEquals(0, radar.getAircraftOnGroundCount());
    }

    @Test
    @DisplayName("Should issue pushback clearance and assign VHF ground frequency")
    void testIssueClearance() {
        when(flightRepository.findById(50L)).thenReturn(Optional.of(flight));
        when(clearanceRepository.save(any(ApronMovementClearance.class))).thenAnswer(inv -> {
            ApronMovementClearance c = inv.getArgument(0);
            c.setId(99L);
            return c;
        });

        IssueClearanceRequest request = new IssueClearanceRequest(
                50L, ClearanceType.PUSHBACK_STARTUP, "Pushback tail west onto Alpha",
                "121.900 MHz", "4721");

        ApronMovementClearanceDto result = atcGroundService.issueClearance(request, "Ground North Controller");

        assertNotNull(result);
        assertEquals("SF101", result.getFlightNumber());
        assertEquals(ClearanceType.PUSHBACK_STARTUP, result.getClearanceType());
        assertEquals("121.900 MHz", result.getAssignedFrequency());
        verify(clearanceRepository).save(any(ApronMovementClearance.class));
    }

    @Test
    @DisplayName("Should update A-CDM milestones and mark de-icing requirement")
    void testUpdateAcdmMilestones() {
        AcdmMilestone milestone = new AcdmMilestone(flight, Instant.now());
        milestone.setId(5L);

        when(acdmRepository.findByFlightId(50L)).thenReturn(Optional.of(milestone));
        when(acdmRepository.save(any(AcdmMilestone.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateAcdmRequest request = new UpdateAcdmRequest();
        request.setDeicingRequired(true);
        request.setTaxiOutDurationMinutes(25);

        AcdmMilestoneDto result = atcGroundService.updateAcdmMilestones(50L, request);

        assertNotNull(result);
        assertTrue(result.isDeicingRequired());
        assertEquals(25, result.getTaxiOutDurationMinutes());
        verify(acdmRepository).save(milestone);
    }
}
