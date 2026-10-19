package com.airline.retail.service;

import com.airline.retail.dto.AirportLoungeDto;
import com.airline.retail.dto.ConcessionStoreDto;
import com.airline.retail.dto.CreateDutyFreeOrderRequest;
import com.airline.retail.dto.DutyFreeOrderDto;
import com.airline.retail.dto.DutyFreeProductDto;
import com.airline.retail.dto.LoungeAccessPassDto;
import com.airline.retail.dto.PurchaseLoungePassRequest;
import com.airline.retail.enums.ProductCategory;

import java.util.List;

public interface RetailLoungeService {

    List<ConcessionStoreDto> getStoresByAirport(Long airportId);

    List<DutyFreeProductDto> getDutyFreeCatalog();

    List<DutyFreeProductDto> getDutyFreeCatalogByCategory(ProductCategory category);

    DutyFreeOrderDto createDutyFreeOrder(CreateDutyFreeOrderRequest request);

    List<DutyFreeOrderDto> getOrdersByBooking(Long bookingId);

    List<AirportLoungeDto> getLoungesByAirport(Long airportId);

    LoungeAccessPassDto purchaseLoungePass(PurchaseLoungePassRequest request);

    LoungeAccessPassDto checkInToLounge(String passNumber);
}
