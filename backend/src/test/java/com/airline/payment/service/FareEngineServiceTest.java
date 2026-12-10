package com.airline.payment.service;

import com.airline.aircraft.entity.Aircraft;
import com.airline.aircraft.entity.AircraftModel;
import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.airline.entity.Airline;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.Route;
import com.airline.flight.repository.FlightRepository;
import com.airline.payment.dto.PriceBreakdownDto;
import com.airline.payment.entity.Coupon;
import com.airline.payment.entity.FareRule;
import com.airline.payment.enums.DiscountType;
import com.airline.payment.repository.CouponRepository;
import com.airline.payment.repository.FareRuleRepository;
import com.airline.payment.service.impl.FareEngineServiceImpl;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FareEngineServiceTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private FareRuleRepository fareRuleRepository;
    @Mock
    private CouponRepository couponRepository;

    private FareEngineService fareService;

    private Flight flight;
    private Airline airline;

    @BeforeEach
    void setUp() {
        fareService = new FareEngineServiceImpl(
                flightRepository,
                seatRepository,
                fareRuleRepository,
                couponRepository
        );

        airline = new Airline("SkyFlow", "SF", "SKF", "SKYFLOW", "US", null);
        airline.setId(1L);

        Route route = new Route();
        route.setId(5L);

        AircraftModel model = new AircraftModel("Boeing 787", "Boeing", 200, 12000, 900);
        Aircraft aircraft = new Aircraft();
        aircraft.setModel(model);

        flight = new Flight();
        flight.setId(10L);
        flight.setAirline(airline);
        flight.setRoute(route);
        flight.setAircraft(aircraft);
        flight.setBaseFare(new BigDecimal("200.00"));
        flight.setScheduledDepartureTime(Instant.now().plus(10, ChronoUnit.DAYS));
        flight.setEconomySeatsAvailable(150); // Low occupancy
        flight.setBusinessSeatsAvailable(20);
        flight.setFirstClassSeatsAvailable(10);
    }

    @Test
    @DisplayName("Should accurately calculate itemized price breakdown with BigDecimal arithmetic")
    void testCalculateFare_StandardBreakdown() {
        FareRule rule = new FareRule(airline, null, CabinClass.ECONOMY, new BigDecimal("0.08"),
                new BigDecimal("10.00"), new BigDecimal("30.00"), new BigDecimal("15.00"));

        when(flightRepository.findById(10L)).thenReturn(Optional.of(flight));
        when(fareRuleRepository.findByAirlineIdAndRouteIdAndCabinClassAndActiveTrue(eq(1L), eq(5L), eq(CabinClass.ECONOMY)))
                .thenReturn(Optional.of(rule));

        PriceBreakdownDto result = fareService.calculateFare(
                10L, CabinClass.ECONOMY, 2, Collections.emptyList(), null);

        assertNotNull(result);
        // Base = 200 * 2 = 400.00
        assertEquals(new BigDecimal("400.00"), result.getBaseFare());
        // Fuel surcharge = 10% of 400 = 40.00
        assertEquals(new BigDecimal("40.00"), result.getFuelSurcharge());
        // Airport tax = 30 * 2 = 60.00
        assertEquals(new BigDecimal("60.00"), result.getAirportTax());
        // VAT = 15% of (400 + 40) = 66.00
        assertEquals(new BigDecimal("66.00"), result.getVatAmount());
        // Grand total = 400 + 40 + 60 + 66 = 566.00
        assertEquals(new BigDecimal("566.00"), result.getGrandTotal());
    }

    @Test
    @DisplayName("Should apply coupon discount and enforce maximum cap")
    void testCalculateFare_WithCouponCap() {
        FareRule rule = new FareRule(airline, null, CabinClass.ECONOMY, new BigDecimal("0.08"),
                new BigDecimal("10.00"), new BigDecimal("30.00"), new BigDecimal("10.00"));

        Coupon coupon = new Coupon("SAVE50", DiscountType.PERCENTAGE, new BigDecimal("20.00"),
                new BigDecimal("100.00"), new BigDecimal("50.00"),
                Instant.now().minus(1, ChronoUnit.DAYS), Instant.now().plus(30, ChronoUnit.DAYS), 100);

        when(flightRepository.findById(10L)).thenReturn(Optional.of(flight));
        when(fareRuleRepository.findByAirlineIdAndRouteIdAndCabinClassAndActiveTrue(any(), any(), any()))
                .thenReturn(Optional.of(rule));
        when(couponRepository.findByCodeIgnoreCaseAndActiveTrue("SAVE50"))
                .thenReturn(Optional.of(coupon));

        PriceBreakdownDto result = fareService.calculateFare(
                10L, CabinClass.ECONOMY, 2, Collections.emptyList(), "SAVE50");

        assertNotNull(result);
        // 20% would be over 100, but cap is 50.00
        assertEquals(new BigDecimal("50.00"), result.getDiscountAmount());
        assertTrue(result.getGrandTotal().compareTo(BigDecimal.ZERO) > 0);
    }
}
