package com.airline.brs.service;

import com.airline.brs.dto.BaggageTrackingScanEventDto;
import com.airline.brs.dto.RecordBaggageScanRequest;
import com.airline.brs.dto.SecurityScreeningLaneDto;

import java.util.List;

public interface BaggageReconciliationService {

    BaggageTrackingScanEventDto recordScan(RecordBaggageScanRequest request);

    List<BaggageTrackingScanEventDto> getScanHistoryByBaggage(Long baggageId);

    List<SecurityScreeningLaneDto> getScreeningLanesByAirport(Long airportId);
}
