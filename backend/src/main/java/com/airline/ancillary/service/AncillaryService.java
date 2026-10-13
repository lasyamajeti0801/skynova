package com.airline.ancillary.service;

import com.airline.ancillary.dto.AddAncillaryOrderRequest;
import com.airline.ancillary.dto.AncillaryItemDto;
import com.airline.ancillary.dto.BookingAncillaryOrderDto;
import com.airline.ancillary.dto.CarbonOffsetContributionDto;
import com.airline.ancillary.dto.InflightMealOptionDto;
import com.airline.ancillary.dto.WifiAccessPassDto;
import com.airline.ancillary.enums.AncillaryCategory;

import java.math.BigDecimal;
import java.util.List;

public interface AncillaryService {

    List<AncillaryItemDto> getCatalog();

    List<AncillaryItemDto> getCatalogByCategory(AncillaryCategory category);

    List<InflightMealOptionDto> getInflightMeals();

    BookingAncillaryOrderDto addAncillaryOrder(AddAncillaryOrderRequest request);

    List<BookingAncillaryOrderDto> getOrdersByBooking(Long bookingId);

    WifiAccessPassDto issueWifiPass(Long bookingId, Long flightId, String planName);

    CarbonOffsetContributionDto contributeCarbonOffset(Long bookingId, Long flightId, BigDecimal co2Kg);
}
