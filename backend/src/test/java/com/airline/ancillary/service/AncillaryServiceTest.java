package com.airline.ancillary.service;

import com.airline.ancillary.dto.AddAncillaryOrderRequest;
import com.airline.ancillary.dto.AncillaryItemDto;
import com.airline.ancillary.dto.BookingAncillaryOrderDto;
import com.airline.ancillary.dto.CarbonOffsetContributionDto;
import com.airline.ancillary.dto.WifiAccessPassDto;
import com.airline.ancillary.entity.AncillaryItem;
import com.airline.ancillary.entity.BookingAncillaryOrder;
import com.airline.ancillary.entity.CarbonOffsetContribution;
import com.airline.ancillary.entity.WifiAccessPass;
import com.airline.ancillary.enums.AncillaryCategory;
import com.airline.ancillary.repository.AncillaryCatalogRepository;
import com.airline.ancillary.repository.BookingAncillaryOrderRepository;
import com.airline.ancillary.repository.CarbonOffsetContributionRepository;
import com.airline.ancillary.repository.InflightMealOptionRepository;
import com.airline.ancillary.repository.WifiAccessPassRepository;
import com.airline.ancillary.service.impl.AncillaryServiceImpl;
import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AncillaryServiceTest {

    @Mock
    private AncillaryCatalogRepository catalogRepository;
    @Mock
    private BookingAncillaryOrderRepository orderRepository;
    @Mock
    private InflightMealOptionRepository mealRepository;
    @Mock
    private WifiAccessPassRepository wifiRepository;
    @Mock
    private CarbonOffsetContributionRepository carbonRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PassengerRepository passengerRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private AncillaryService ancillaryService;

    private Booking booking;
    private Flight flight;
    private AncillaryItem item;

    @BeforeEach
    void setUp() {
        ancillaryService = new AncillaryServiceImpl(
                catalogRepository,
                orderRepository,
                mealRepository,
                wifiRepository,
                carbonRepository,
                bookingRepository,
                passengerRepository,
                flightRepository,
                auditService
        );

        booking = new Booking();
        booking.setId(10L);
        booking.setPnr("SKY123");

        flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF202");

        item = new AncillaryItem(
                "WIFI-FLT-SURF",
                AncillaryCategory.SATELLITE_WIFI,
                "Full Flight Satellite Wi-Fi",
                "High speed internet",
                new BigDecimal("18.50"),
                "USD",
                "ALL",
                true
        );
        item.setId(1L);
    }

    @Test
    @DisplayName("Should retrieve active catalog items")
    void testGetCatalog() {
        when(catalogRepository.findByIsActiveTrue()).thenReturn(List.of(item));

        List<AncillaryItemDto> catalog = ancillaryService.getCatalog();

        assertNotNull(catalog);
        assertEquals(1, catalog.size());
        assertEquals("WIFI-FLT-SURF", catalog.get(0).getServiceCode());
        assertEquals(new BigDecimal("18.50"), catalog.get(0).getPrice());
    }

    @Test
    @DisplayName("Should add ancillary order to booking and calculate total price")
    void testAddAncillaryOrder() {
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(catalogRepository.findById(1L)).thenReturn(Optional.of(item));
        when(orderRepository.save(any(BookingAncillaryOrder.class))).thenAnswer(inv -> {
            BookingAncillaryOrder o = inv.getArgument(0);
            o.setId(50L);
            return o;
        });

        AddAncillaryOrderRequest request = new AddAncillaryOrderRequest(
                10L, 1L, null, null, 2, "High priority seat delivery");

        BookingAncillaryOrderDto result = ancillaryService.addAncillaryOrder(request);

        assertNotNull(result);
        assertEquals(2, result.getQuantity());
        assertEquals(new BigDecimal("18.50"), result.getUnitPrice());
        assertEquals(new BigDecimal("37.00"), result.getTotalPrice());
        verify(orderRepository).save(any(BookingAncillaryOrder.class));
    }

    @Test
    @DisplayName("Should issue Wi-Fi access pass voucher")
    void testIssueWifiPass() {
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(wifiRepository.save(any(WifiAccessPass.class))).thenAnswer(inv -> {
            WifiAccessPass p = inv.getArgument(0);
            p.setId(77L);
            return p;
        });

        WifiAccessPassDto pass = ancillaryService.issueWifiPass(10L, 100L, "Premium Streaming Wi-Fi");

        assertNotNull(pass);
        assertTrue(pass.getAccessVoucherCode().startsWith("WIFI-"));
        assertEquals("SF202", pass.getFlightNumber());
        assertEquals("ACTIVE", pass.getStatus());
    }

    @Test
    @DisplayName("Should calculate carbon offset cost and generate SAF certificate")
    void testContributeCarbonOffset() {
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(carbonRepository.save(any(CarbonOffsetContribution.class))).thenAnswer(inv -> {
            CarbonOffsetContribution c = inv.getArgument(0);
            c.setId(88L);
            return c;
        });

        // 500kg CO2 * $0.024/kg = $12.00
        CarbonOffsetContributionDto cert = ancillaryService.contributeCarbonOffset(
                10L, 100L, new BigDecimal("500"));

        assertNotNull(cert);
        assertTrue(cert.getCertificateNumber().startsWith("SAF-"));
        assertEquals(new BigDecimal("12.00"), cert.getContributionAmount());
        assertEquals(new BigDecimal("0.80"), cert.getSafInvestmentShare());
    }
}
