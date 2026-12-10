package com.airline.baggage.service.impl;

import com.airline.aircraft.entity.AircraftModel;
import com.airline.baggage.dto.CargoHoldWeightBalanceDto;
import com.airline.baggage.enums.CargoCompartment;
import com.airline.baggage.repository.BaggageItemRepository;
import com.airline.baggage.service.WeightAndBalanceService;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class WeightAndBalanceServiceImpl implements WeightAndBalanceService {

    private final FlightRepository flightRepository;
    private final BaggageItemRepository baggageRepository;

    public WeightAndBalanceServiceImpl(
            FlightRepository flightRepository,
            BaggageItemRepository baggageRepository) {
        this.flightRepository = flightRepository;
        this.baggageRepository = baggageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CargoHoldWeightBalanceDto calculateWeightAndBalance(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        AircraftModel model = flight.getAircraft().getModel();
        int totalCapacity = model.getSeatingCapacity();

        // 1. Baggage weights per cargo hold
        BigDecimal fwdHold = baggageRepository.sumWeightByFlightIdAndCargoCompartment(flightId, CargoCompartment.FORWARD_HOLD);
        BigDecimal aftHold = baggageRepository.sumWeightByFlightIdAndCargoCompartment(flightId, CargoCompartment.AFT_HOLD);
        BigDecimal bulkHold = baggageRepository.sumWeightByFlightIdAndCargoCompartment(flightId, CargoCompartment.BULK_HOLD);
        BigDecimal totalBaggage = fwdHold.add(aftHold).add(bulkHold);

        // 2. Estimated passenger weight (Standard 80 kg per passenger)
        int availableSeats = flight.getEconomySeatsAvailable() + flight.getBusinessSeatsAvailable() + flight.getFirstClassSeatsAvailable();
        int bookedPax = Math.max(0, totalCapacity - availableSeats);
        BigDecimal paxWeight = BigDecimal.valueOf(bookedPax).multiply(new BigDecimal("80.00"));

        // 3. Total payload
        BigDecimal totalPayload = totalBaggage.add(paxWeight);

        // 4. Structural limits
        BigDecimal maxCargo = BigDecimal.valueOf(totalCapacity).multiply(new BigDecimal("35.00")); // ~35kg cargo allowance per pax
        BigDecimal maxTakeoff = BigDecimal.valueOf(totalCapacity).multiply(new BigDecimal("450.00")); // approx MTOW

        // 5. Center of Gravity (CG % MAC) calculation
        // Baseline trim target = 25.0% MAC. Aft weight pulls CG aft (+), Forward pulls CG fwd (-)
        BigDecimal deltaCg = BigDecimal.ZERO;
        if (totalBaggage.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal diff = aftHold.subtract(fwdHold);
            deltaCg = diff.divide(totalBaggage, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("8.00")); // sensitivity factor
        }

        BigDecimal cgMac = new BigDecimal("25.00").add(deltaCg).setScale(2, RoundingMode.HALF_UP);

        // 6. Balance status determination
        String balanceStatus;
        if (totalBaggage.compareTo(maxCargo) > 0) {
            balanceStatus = "OVERWEIGHT";
        } else if (cgMac.compareTo(new BigDecimal("18.00")) < 0) {
            balanceStatus = "FORWARD_HEAVY";
        } else if (cgMac.compareTo(new BigDecimal("32.00")) > 0) {
            balanceStatus = "AFT_HEAVY";
        } else {
            balanceStatus = "OPTIMAL";
        }

        boolean cleared = "OPTIMAL".equals(balanceStatus) && totalPayload.compareTo(maxTakeoff) <= 0;

        return new CargoHoldWeightBalanceDto(
                flight.getId(),
                flight.getFlightNumber(),
                model.getModelName(),
                flight.getAircraft().getRegistrationNumber(),
                fwdHold.setScale(2, RoundingMode.HALF_UP),
                aftHold.setScale(2, RoundingMode.HALF_UP),
                bulkHold.setScale(2, RoundingMode.HALF_UP),
                totalBaggage.setScale(2, RoundingMode.HALF_UP),
                paxWeight.setScale(2, RoundingMode.HALF_UP),
                totalPayload.setScale(2, RoundingMode.HALF_UP),
                maxCargo.setScale(2, RoundingMode.HALF_UP),
                maxTakeoff.setScale(2, RoundingMode.HALF_UP),
                cgMac,
                balanceStatus,
                cleared
        );
    }
}
