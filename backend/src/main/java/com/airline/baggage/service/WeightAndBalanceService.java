package com.airline.baggage.service;

import com.airline.baggage.dto.CargoHoldWeightBalanceDto;

public interface WeightAndBalanceService {

    CargoHoldWeightBalanceDto calculateWeightAndBalance(Long flightId);
}
