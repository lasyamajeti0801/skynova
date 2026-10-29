package com.airline.guidance.service;

import com.airline.airport.entity.Airport;
import com.airline.audit.service.AuditService;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.guidance.dto.AerodromeSurfaceNodeDto;
import com.airline.guidance.dto.AerodromeTaxiClearanceDto;
import com.airline.guidance.dto.IssueTaxiClearanceRequest;
import com.airline.guidance.entity.AerodromeSurfaceNode;
import com.airline.guidance.entity.AerodromeTaxiClearance;
import com.airline.guidance.enums.AerodromeNodeType;
import com.airline.guidance.enums.TaxiClearanceStatus;
import com.airline.guidance.repository.AerodromeSurfaceNodeRepository;
import com.airline.guidance.repository.AerodromeTaxiClearanceRepository;
import com.airline.guidance.service.impl.AerodromeGuidanceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AerodromeGuidanceServiceTest {

    @Mock
    private AerodromeSurfaceNodeRepository nodeRepository;
    @Mock
    private AerodromeTaxiClearanceRepository clearanceRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private AerodromeGuidanceService guidanceService;

    private Airport airport;
    private Flight flight;
    private AerodromeSurfaceNode node;

    @BeforeEach
    void setUp() {
        guidanceService = new AerodromeGuidanceServiceImpl(
                nodeRepository,
                clearanceRepository,
                flightRepository,
                auditService
        );

        airport = new Airport();
        airport.setId(1L);
        airport.setIataCode("JFK");

        flight = new Flight();
        flight.setId(5L);
        flight.setFlightNumber("SK-101");

        node = new AerodromeSurfaceNode(
                airport, "JFK-HOLD-RWY-04L-K",
                AerodromeNodeType.RUNWAY_HOLDING_POINT,
                new BigDecimal("40.6462000"), new BigDecimal("-73.7856000"),
                true, true
        );
        node.setId(20L);
    }

    @Test
    @DisplayName("Should toggle CAT III runway stopbar illumination")
    void testToggleStopBar() {
        when(nodeRepository.findById(20L)).thenReturn(Optional.of(node));
        when(nodeRepository.save(any(AerodromeSurfaceNode.class))).thenReturn(node);

        AerodromeSurfaceNodeDto result = guidanceService.toggleStopBar(20L, false);

        assertNotNull(result);
        assertFalse(result.isStopbarIlluminated());
        verify(nodeRepository).save(any(AerodromeSurfaceNode.class));
    }

    @Test
    @DisplayName("Should issue progressive taxiway routing clearance")
    void testIssueTaxiClearance() {
        when(flightRepository.findById(5L)).thenReturn(Optional.of(flight));
        when(clearanceRepository.save(any(AerodromeTaxiClearance.class))).thenAnswer(inv -> {
            AerodromeTaxiClearance c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });

        IssueTaxiClearanceRequest request = new IssueTaxiClearanceRequest(
                5L, "STAND B22", "HOLD 04L",
                "STAND B22 -> TWY A -> TWY K -> HOLD 04L",
                "4721", 220, "GROUND CONTROL"
        );

        AerodromeTaxiClearanceDto result = guidanceService.issueTaxiClearance(request);

        assertNotNull(result);
        assertTrue(result.getClearanceCode().startsWith("TXC-"));
        assertEquals("STAND B22", result.getOriginNode());
        assertEquals("HOLD 04L", result.getDestinationNode());
        assertEquals(TaxiClearanceStatus.ISSUED, result.getClearanceStatus());
        verify(clearanceRepository).save(any(AerodromeTaxiClearance.class));
    }
}
