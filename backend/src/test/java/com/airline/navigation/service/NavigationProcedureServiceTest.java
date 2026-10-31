package com.airline.navigation.service;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.navigation.dto.CreateNavigationProcedureRequest;
import com.airline.navigation.dto.NavigationProcedureDto;
import com.airline.navigation.entity.NavigationProcedure;
import com.airline.navigation.enums.NavigationProcedureType;
import com.airline.navigation.repository.NavigationProcedureRepository;
import com.airline.navigation.service.impl.NavigationProcedureServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NavigationProcedureServiceTest {

    @Mock
    private NavigationProcedureRepository procedureRepository;
    @Mock
    private AirportRepository airportRepository;
    @Mock
    private AuditService auditService;

    private NavigationProcedureService procedureService;

    private Airport airport;
    private NavigationProcedure procedure;

    @BeforeEach
    void setUp() {
        procedureService = new NavigationProcedureServiceImpl(
                procedureRepository,
                airportRepository,
                auditService
        );

        airport = new Airport();
        airport.setId(1L);
        airport.setIataCode("JFK");

        procedure = new NavigationProcedure(
                airport, "BETTE6", NavigationProcedureType.SID, "04L", 18000, 5000);
        procedure.setId(10L);
    }

    @Test
    @DisplayName("Should create navigation instrument procedure")
    void testCreateProcedure() {
        when(airportRepository.findById(1L)).thenReturn(Optional.of(airport));
        when(procedureRepository.findByAirportIdAndProcedureNameAndProcedureType(1L, "BETTE6", NavigationProcedureType.SID))
                .thenReturn(Optional.empty());
        when(procedureRepository.save(any(NavigationProcedure.class))).thenReturn(procedure);

        CreateNavigationProcedureRequest request = new CreateNavigationProcedureRequest(
                1L, "BETTE6", NavigationProcedureType.SID, "04L", 18000, 5000);

        NavigationProcedureDto result = procedureService.createProcedure(request);

        assertNotNull(result);
        assertEquals("BETTE6", result.getProcedureName());
        assertEquals(NavigationProcedureType.SID, result.getProcedureType());
        verify(procedureRepository).save(any(NavigationProcedure.class));
    }

    @Test
    @DisplayName("Should retrieve procedures by airport")
    void testGetProceduresByAirport() {
        when(procedureRepository.findByAirportId(1L)).thenReturn(List.of(procedure));

        List<NavigationProcedureDto> results = procedureService.getProceduresByAirport(1L);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("JFK", results.get(0).getAirportIata());
    }
}
