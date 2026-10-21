package com.airline.cargo.service;

import com.airline.airport.entity.Airport;
import com.airline.airport.repository.AirportRepository;
import com.airline.audit.service.AuditService;
import com.airline.cargo.dto.AirWaybillDto;
import com.airline.cargo.dto.AssignCargoToUldRequest;
import com.airline.cargo.dto.CargoUldManifestItemDto;
import com.airline.cargo.dto.CreateAirWaybillRequest;
import com.airline.cargo.entity.AirWaybill;
import com.airline.cargo.entity.CargoUldManifestItem;
import com.airline.cargo.entity.UnitLoadDevice;
import com.airline.cargo.enums.AwbStatus;
import com.airline.cargo.enums.SpecialHandlingCode;
import com.airline.cargo.enums.UldServiceability;
import com.airline.cargo.enums.UldType;
import com.airline.cargo.repository.AirWaybillRepository;
import com.airline.cargo.repository.CargoUldManifestItemRepository;
import com.airline.cargo.repository.UnitLoadDeviceRepository;
import com.airline.cargo.service.impl.CargoLogisticsServiceImpl;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CargoLogisticsServiceTest {

    @Mock
    private AirWaybillRepository awbRepository;
    @Mock
    private UnitLoadDeviceRepository uldRepository;
    @Mock
    private CargoUldManifestItemRepository manifestRepository;
    @Mock
    private AirportRepository airportRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private CargoLogisticsService cargoService;

    private Airport originAirport;
    private Airport destAirport;
    private UnitLoadDevice uld;
    private AirWaybill awb;

    @BeforeEach
    void setUp() {
        cargoService = new CargoLogisticsServiceImpl(
                awbRepository,
                uldRepository,
                manifestRepository,
                airportRepository,
                flightRepository,
                auditService
        );

        originAirport = new Airport();
        originAirport.setId(1L);
        originAirport.setIataCode("JFK");

        destAirport = new Airport();
        destAirport.setId(2L);
        destAirport.setIataCode("LHR");

        uld = new UnitLoadDevice();
        uld.setId(10L);
        uld.setUldCode("AKE12345AA");
        uld.setUldType(UldType.AKE_LD3);
        uld.setTareWeightKg(new BigDecimal("82.00"));
        uld.setMaxGrossWeightKg(new BigDecimal("1588.00"));
        uld.setServiceabilityStatus(UldServiceability.SERVICEABLE);

        awb = new AirWaybill();
        awb.setId(20L);
        awb.setAwbNumber("176-12345678");
        awb.setOriginAirport(originAirport);
        awb.setDestinationAirport(destAirport);
        awb.setShipperName("Pharma Corp");
        awb.setConsigneeName("NHS London");
        awb.setPiecesCount(5);
        awb.setGrossWeightKg(new BigDecimal("300.00"));
        awb.setChargeableWeightKg(new BigDecimal("320.00"));
        awb.setNatureOfGoods("Vaccines");
        awb.setAwbStatus(AwbStatus.BOOKED);
    }

    @Test
    @DisplayName("Should book Air Waybill and format 11-digit IATA AWB number")
    void testBookAirWaybill() {
        when(airportRepository.findById(1L)).thenReturn(Optional.of(originAirport));
        when(airportRepository.findById(2L)).thenReturn(Optional.of(destAirport));
        when(awbRepository.save(any(AirWaybill.class))).thenAnswer(inv -> {
            AirWaybill a = inv.getArgument(0);
            a.setId(100L);
            return a;
        });

        CreateAirWaybillRequest request = new CreateAirWaybillRequest(
                null, 1L, 2L, "Global Logistics", "Euro Trading",
                10, new BigDecimal("500.00"), new BigDecimal("550.00"),
                new BigDecimal("50000.00"), "Electronic Parts", SpecialHandlingCode.GEN);

        AirWaybillDto result = cargoService.bookAirWaybill(request);

        assertNotNull(result);
        assertTrue(result.getAwbNumber().startsWith("176-"));
        assertEquals(AwbStatus.BOOKED, result.getAwbStatus());
        verify(awbRepository).save(any(AirWaybill.class));
    }

    @Test
    @DisplayName("Should load cargo into ULD container and update AWB status")
    void testLoadAwbIntoUld() {
        when(uldRepository.findById(10L)).thenReturn(Optional.of(uld));
        when(awbRepository.findById(20L)).thenReturn(Optional.of(awb));
        when(manifestRepository.findByUldId(10L)).thenReturn(Collections.emptyList());
        when(manifestRepository.save(any(CargoUldManifestItem.class))).thenAnswer(inv -> {
            CargoUldManifestItem item = inv.getArgument(0);
            item.setId(500L);
            return item;
        });

        AssignCargoToUldRequest request = new AssignCargoToUldRequest(
                10L, 20L, 5, new BigDecimal("300.00"), "FWD");

        CargoUldManifestItemDto result = cargoService.loadAwbIntoUld(request);

        assertNotNull(result);
        assertEquals(AwbStatus.LOADED, awb.getAwbStatus());
        verify(manifestRepository).save(any(CargoUldManifestItem.class));
    }
}
