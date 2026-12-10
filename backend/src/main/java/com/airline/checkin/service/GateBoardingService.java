package com.airline.checkin.service;

import com.airline.checkin.dto.BoardingManifestDto;
import com.airline.checkin.dto.GateScanRequest;
import com.airline.checkin.dto.GateScanResponse;

public interface GateBoardingService {

    GateScanResponse scanBoardingPass(GateScanRequest request);

    BoardingManifestDto getBoardingManifest(Long flightId);
}
