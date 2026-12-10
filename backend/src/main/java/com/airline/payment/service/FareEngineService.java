package com.airline.payment.service;

import com.airline.aircraft.enums.CabinClass;
import com.airline.flight.entity.Flight;
import com.airline.payment.dto.PriceBreakdownDto;

import java.math.BigDecimal;
import java.util.List;

public interface FareEngineService {

    PriceBreakdownDto calculateFare(Long flightId, CabinClass cabinClass, int passengerCount,
                                    List<Long> seatIds, String couponCode);

    BigDecimal getDynamicPricingMultiplier(Flight flight);
}
