package com.airline.retail.service;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.retail.dto.CreateDutyFreeOrderRequest;
import com.airline.retail.dto.DutyFreeOrderDto;
import com.airline.retail.dto.DutyFreeProductDto;
import com.airline.retail.dto.LoungeAccessPassDto;
import com.airline.retail.dto.PurchaseLoungePassRequest;
import com.airline.retail.entity.AirportLounge;
import com.airline.retail.entity.ConcessionStore;
import com.airline.retail.entity.DutyFreeOrder;
import com.airline.retail.entity.DutyFreeProduct;
import com.airline.retail.entity.LoungeAccessPass;
import com.airline.retail.enums.LoungeTierAccess;
import com.airline.retail.enums.PickupType;
import com.airline.retail.enums.ProductCategory;
import com.airline.retail.enums.StoreCategory;
import com.airline.retail.repository.AirportLoungeRepository;
import com.airline.retail.repository.ConcessionStoreRepository;
import com.airline.retail.repository.DutyFreeOrderRepository;
import com.airline.retail.repository.DutyFreeProductRepository;
import com.airline.retail.repository.LoungeAccessPassRepository;
import com.airline.retail.service.impl.RetailLoungeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetailLoungeServiceTest {

    @Mock
    private ConcessionStoreRepository storeRepository;
    @Mock
    private DutyFreeProductRepository productRepository;
    @Mock
    private DutyFreeOrderRepository orderRepository;
    @Mock
    private AirportLoungeRepository loungeRepository;
    @Mock
    private LoungeAccessPassRepository passRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private AuditService auditService;

    private RetailLoungeService retailService;

    private ConcessionStore store;
    private DutyFreeProduct product;
    private Booking booking;
    private AirportLounge lounge;

    @BeforeEach
    void setUp() {
        retailService = new RetailLoungeServiceImpl(
                storeRepository,
                productRepository,
                orderRepository,
                loungeRepository,
                passRepository,
                bookingRepository,
                auditService
        );

        store = new ConcessionStore();
        store.setId(1L);
        store.setStoreName("World Duty Free");
        store.setStoreCategory(StoreCategory.DUTY_FREE);
        store.setTerminal("Terminal 4");
        store.setLocationGateRef("Gate B22");

        product = new DutyFreeProduct(
                store, "PERF-CH-01", "Chanel No. 5", "Chanel",
                ProductCategory.PERFUMES_COSMETICS,
                new BigDecimal("150.00"), new BigDecimal("120.00"),
                "USD", 25, true, true);
        product.setId(10L);

        booking = new Booking();
        booking.setId(5L);
        booking.setPnr("SKY999");

        lounge = new AirportLounge(
                null, "SkyHigh Diamond Lounge", "Terminal 4",
                LoungeTierAccess.ALL_PREMIUM, 100, new BigDecimal("75.00"),
                true, true, false, true);
        lounge.setId(20L);
    }

    @Test
    @DisplayName("Should retrieve active duty-free catalog with savings calculation")
    void testGetDutyFreeCatalog() {
        when(productRepository.findByIsActiveTrue()).thenReturn(List.of(product));

        List<DutyFreeProductDto> catalog = retailService.getDutyFreeCatalog();

        assertNotNull(catalog);
        assertEquals(1, catalog.size());
        assertEquals("Chanel No. 5", catalog.get(0).getProductName());
        assertEquals(new BigDecimal("20.0"), catalog.get(0).getSavingsPercent());
    }

    @Test
    @DisplayName("Should place duty-free order, reduce inventory, and calculate total")
    void testCreateDutyFreeOrder() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(booking));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(DutyFreeOrder.class))).thenAnswer(inv -> {
            DutyFreeOrder o = inv.getArgument(0);
            o.setId(100L);
            return o;
        });

        CreateDutyFreeOrderRequest request = new CreateDutyFreeOrderRequest(5L, 10L, 2, PickupType.GATE_DELIVERY);

        DutyFreeOrderDto order = retailService.createDutyFreeOrder(request);

        assertNotNull(order);
        assertEquals(2, order.getQuantity());
        assertEquals(new BigDecimal("240.00"), order.getTotalPrice());
        assertEquals(23, product.getStockQuantity());
        verify(orderRepository).save(any(DutyFreeOrder.class));
    }

    @Test
    @DisplayName("Should purchase lounge day pass with unique access code")
    void testPurchaseLoungePass() {
        when(loungeRepository.findById(20L)).thenReturn(Optional.of(lounge));
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(booking));
        when(passRepository.save(any(LoungeAccessPass.class))).thenAnswer(inv -> {
            LoungeAccessPass p = inv.getArgument(0);
            p.setId(200L);
            return p;
        });

        PurchaseLoungePassRequest request = new PurchaseLoungePassRequest(
                20L, 5L, "Jane Doe", LocalDate.now());

        LoungeAccessPassDto pass = retailService.purchaseLoungePass(request);

        assertNotNull(pass);
        assertTrue(pass.getPassNumber().startsWith("LNG-"));
        assertEquals("Jane Doe", pass.getPassengerName());
        verify(passRepository).save(any(LoungeAccessPass.class));
    }
}
