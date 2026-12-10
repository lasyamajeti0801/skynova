package com.airline.baggage.service;

import com.airline.baggage.dto.BaggageItemDto;
import com.airline.baggage.dto.BaggageTrackingDto;
import com.airline.baggage.dto.RegisterBaggageRequest;
import com.airline.baggage.dto.ScanBaggageRequest;

import java.util.List;

public interface BaggageHandlingService {

    BaggageItemDto registerBaggage(RegisterBaggageRequest request);

    BaggageItemDto scanBaggage(ScanBaggageRequest request);

    BaggageTrackingDto trackBaggageByTag(String tagNumber);

    List<BaggageItemDto> getBaggageByPnr(String pnr);

    List<BaggageItemDto> getBaggageByFlight(Long flightId);
}
