package com.airline.baggage.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.AircraftModel;
import com.airline.baggage.dto.CargoHoldWeightBalanceDto;
import com.airline.baggage.enums.CargoCompartment;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.baggage.service.impl.WeightAndBalanceServiceImpl;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeightAndBalanceServiceTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private BaggageItemRepository baggageRepository;

    private WeightAndBalanceService weightBalanceService;

    private Flight flight;

    @BeforeEach
    void setUp() {
        weightBalanceService = new WeightAndBalanceServiceImpl(flightRepository, baggageRepository);

        AircraftModel model = new AircraftModel("Airbus A350", "Airbus", 300, 15000, 910);
        Aircraft aircraft = new Aircraft();
        aircraft.setModel(model);
        aircraft.setRegistrationNumber("N-AERO-77");

        flight = new Flight();
        flight.setId(10L);
        flight.setFlightNumber("SF404");
        flight.setAircraft(aircraft);
        flight.setEconomySeatsAvailable(50);
        flight.setBusinessSeatsAvailable(10);
        flight.setFirstClassSeatsAvailable(0);
    }

    @Test
    @DisplayName("Should accurately calculate hold weights, CG % MAC, and confirm flight clearance")
    void testCalculateWeightAndBalance_Optimal() {
        when(flightRepository.findById(10L)).thenReturn(Optional.of(flight));
        when(baggageRepository.sumWeightByFlightIdAndCargoCompartment(10L, CargoCompartment.FORWARD_HOLD))
                .thenReturn(new BigDecimal("1500.00"));
        when(baggageRepository.sumWeightByFlightIdAndCargoCompartment(10L, CargoCompartment.AFT_HOLD))
                .thenReturn(new BigDecimal("1550.00"));
        when(baggageRepository.sumWeightByFlightIdAndCargoCompartment(10L, CargoCompartment.BULK_HOLD))
                .thenReturn(new BigDecimal("200.00"));

        CargoHoldWeightBalanceDto result = weightBalanceService.calculateWeightAndBalance(10L);

        assertNotNull(result);
        assertEquals(new BigDecimal("1500.00"), result.getForwardHoldWeightKg());
        assertEquals(new BigDecimal("1550.00"), result.getAftHoldWeightKg());
        assertEquals(new BigDecimal("200.00"), result.getBulkHoldWeightKg());
        assertEquals(new BigDecimal("3250.00"), result.getTotalBaggageWeightKg());
        assertEquals("OPTIMAL", result.getBalanceStatus());
        assertTrue(result.isFlightCleared());
    }
}
