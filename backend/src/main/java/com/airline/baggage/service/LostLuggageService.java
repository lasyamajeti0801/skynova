package com.airline.baggage.service;

import com.airline.baggage.dto.FilePirClaimRequest;
import com.airline.baggage.dto.LostLuggageClaimDto;
import com.airline.baggage.dto.UpdatePirStatusRequest;

import java.util.List;

public interface LostLuggageService {

    LostLuggageClaimDto fileClaim(FilePirClaimRequest request);

    LostLuggageClaimDto updateClaimStatus(String pirReference, UpdatePirStatusRequest request);

    LostLuggageClaimDto getClaimByReference(String pirReference);

    List<LostLuggageClaimDto> getClaimsByBooking(String pnr);
}
