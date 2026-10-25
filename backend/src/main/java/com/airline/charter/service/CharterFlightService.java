package com.airline.charter.service;

import com.airline.charter.dto.CharterAircraftDto;
import com.airline.charter.dto.CharterQuoteDto;
import com.airline.charter.dto.RequestCharterQuoteRequest;

import java.util.List;

public interface CharterFlightService {

    List<CharterAircraftDto> getAvailableFleet();

    CharterQuoteDto createQuote(RequestCharterQuoteRequest request);

    CharterQuoteDto getQuoteByNumber(String quoteNumber);

    CharterQuoteDto acceptQuote(String quoteNumber);

    List<CharterQuoteDto> getQuotesByClient(String clientEmail);
}
