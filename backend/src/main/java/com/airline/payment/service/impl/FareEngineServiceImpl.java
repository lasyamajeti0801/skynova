package com.airline.payment.service.impl;

import com.airline.aircraft.entity.Seat;
import com.airline.aircraft.enums.CabinClass;
import com.airline.aircraft.enums.SeatType;
import com.airline.aircraft.repository.SeatRepository;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.payment.dto.PriceBreakdownDto;
import com.airline.payment.entity.Coupon;
import com.airline.payment.entity.FareRule;
import com.airline.payment.enums.DiscountType;
import com.airline.payment.repository.CouponRepository;
import com.airline.payment.repository.FareRuleRepository;
import com.airline.payment.service.FareEngineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class FareEngineServiceImpl implements FareEngineService {

    private final FlightRepository flightRepository;
    private final SeatRepository seatRepository;
    private final FareRuleRepository fareRuleRepository;
    private final CouponRepository couponRepository;

    public FareEngineServiceImpl(
            FlightRepository flightRepository,
            SeatRepository seatRepository,
            FareRuleRepository fareRuleRepository,
            CouponRepository couponRepository) {
        this.flightRepository = flightRepository;
        this.seatRepository = seatRepository;
        this.fareRuleRepository = fareRuleRepository;
        this.couponRepository = couponRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PriceBreakdownDto calculateFare(Long flightId, CabinClass cabinClass, int passengerCount,
                                           List<Long> seatIds, String couponCode) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        // 1. Cabin class multiplier
        BigDecimal classMultiplier = switch (cabinClass) {
            case ECONOMY -> BigDecimal.ONE;
            case PREMIUM_ECONOMY -> new BigDecimal("1.40");
            case BUSINESS -> new BigDecimal("2.50");
            case FIRST -> new BigDecimal("4.00");
        };

        // 2. Dynamic pricing multiplier
        BigDecimal dynamicMultiplier = getDynamicPricingMultiplier(flight);

        // 3. Base fare calculation
        BigDecimal singleBaseFare = flight.getBaseFare()
                .multiply(classMultiplier)
                .multiply(dynamicMultiplier)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalBaseFare = singleBaseFare.multiply(BigDecimal.valueOf(passengerCount))
                .setScale(2, RoundingMode.HALF_UP);

        // 4. Seat Surcharges (e.g. emergency exit extra legroom)
        BigDecimal seatSurcharges = BigDecimal.ZERO;
        if (seatIds != null && !seatIds.isEmpty()) {
            for (Long seatId : seatIds) {
                Optional<Seat> seatOpt = seatRepository.findById(seatId);
                if (seatOpt.isPresent() && seatOpt.get().getSeatType() == SeatType.EMERGENCY_EXIT) {
                    seatSurcharges = seatSurcharges.add(new BigDecimal("25.00"));
                }
            }
        }
        seatSurcharges = seatSurcharges.setScale(2, RoundingMode.HALF_UP);

        // 5. Look up Fare Rule tax rates for carrier/route
        Optional<FareRule> ruleOpt = fareRuleRepository.findByAirlineIdAndRouteIdAndCabinClassAndActiveTrue(
                flight.getAirline().getId(), flight.getRoute().getId(), cabinClass);

        FareRule rule = ruleOpt.orElseGet(() ->
                fareRuleRepository.findFirstByAirlineIdAndCabinClassAndActiveTrue(
                        flight.getAirline().getId(), cabinClass).orElse(null));

        BigDecimal fuelPercent = (rule != null) ? rule.getFuelSurchargePercent() : new BigDecimal("12.50");
        BigDecimal airportTaxRate = (rule != null) ? rule.getAirportTax() : new BigDecimal("35.00");
        BigDecimal vatPercent = (rule != null) ? rule.getVatPercent() : new BigDecimal("18.00");

        // 6. Fuel Surcharge = baseFare * (fuelPercent / 100)
        BigDecimal fuelSurcharge = totalBaseFare.multiply(fuelPercent)
                .divide(new BigDecimal("100.00"), 2, RoundingMode.HALF_UP);

        // 7. Airport Passenger Facility Charge (PFC)
        BigDecimal airportTax = airportTaxRate.multiply(BigDecimal.valueOf(passengerCount))
                .setScale(2, RoundingMode.HALF_UP);

        // 8. VAT / Sales Tax on (Base + Fuel + Seats)
        BigDecimal taxableSubtotal = totalBaseFare.add(fuelSurcharge).add(seatSurcharges);
        BigDecimal vatAmount = taxableSubtotal.multiply(vatPercent)
                .divide(new BigDecimal("100.00"), 2, RoundingMode.HALF_UP);

        // 9. Subtotal before discounts
        BigDecimal subtotal = totalBaseFare.add(seatSurcharges).add(fuelSurcharge).add(airportTax).add(vatAmount);

        // 10. Promotional Coupon Discount
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            Optional<Coupon> couponOpt = couponRepository.findByCodeIgnoreCaseAndActiveTrue(couponCode.trim());
            if (couponOpt.isPresent()) {
                Coupon coupon = couponOpt.get();
                if (coupon.isValidNow() && subtotal.compareTo(coupon.getMinBookingAmount()) >= 0) {
                    if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
                        discountAmount = subtotal.multiply(coupon.getDiscountValue())
                                .divide(new BigDecimal("100.00"), 2, RoundingMode.HALF_UP);
                        if (coupon.getMaxDiscountCap() != null && discountAmount.compareTo(coupon.getMaxDiscountCap()) > 0) {
                            discountAmount = coupon.getMaxDiscountCap();
                        }
                    } else {
                        discountAmount = coupon.getDiscountValue();
                    }
                }
            }
        }
        discountAmount = discountAmount.setScale(2, RoundingMode.HALF_UP);

        // 11. Grand Total
        BigDecimal grandTotal = subtotal.subtract(discountAmount).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return new PriceBreakdownDto(
                totalBaseFare,
                seatSurcharges,
                fuelSurcharge,
                airportTax,
                vatAmount,
                discountAmount,
                grandTotal,
                "USD"
        );
    }

    @Override
    public BigDecimal getDynamicPricingMultiplier(Flight flight) {
        BigDecimal multiplier = BigDecimal.ONE;

        // Load factor calculation
        int totalCapacity = flight.getAircraft().getModel().getSeatingCapacity();
        if (totalCapacity > 0) {
            int available = flight.getEconomySeatsAvailable() + flight.getBusinessSeatsAvailable() + flight.getFirstClassSeatsAvailable();
            int booked = Math.max(0, totalCapacity - available);
            double loadFactor = (double) booked / totalCapacity;

            if (loadFactor >= 0.85) {
                multiplier = multiplier.multiply(new BigDecimal("1.30"));
            } else if (loadFactor >= 0.65) {
                multiplier = multiplier.multiply(new BigDecimal("1.15"));
            }
        }

        // Days before departure factor
        if (flight.getScheduledDepartureTime() != null) {
            Duration durationToDeparture = Duration.between(Instant.now(), flight.getScheduledDepartureTime());
            if (!durationToDeparture.isNegative() && durationToDeparture.toHours() < 48) {
                multiplier = multiplier.multiply(new BigDecimal("1.20"));
            }
        }

        return multiplier.setScale(2, RoundingMode.HALF_UP);
    }
}
