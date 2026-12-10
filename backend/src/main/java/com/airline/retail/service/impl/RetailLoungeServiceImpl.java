package com.airline.retail.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.retail.dto.AirportLoungeDto;
import com.airline.retail.dto.ConcessionStoreDto;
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
import com.airline.retail.enums.ProductCategory;
import com.airline.retail.repository.AirportLoungeRepository;
import com.airline.retail.repository.ConcessionStoreRepository;
import com.airline.retail.repository.DutyFreeOrderRepository;
import com.airline.retail.repository.DutyFreeProductRepository;
import com.airline.retail.repository.LoungeAccessPassRepository;
import com.airline.retail.service.RetailLoungeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RetailLoungeServiceImpl implements RetailLoungeService {

    private final ConcessionStoreRepository storeRepository;
    private final DutyFreeProductRepository productRepository;
    private final DutyFreeOrderRepository orderRepository;
    private final AirportLoungeRepository loungeRepository;
    private final LoungeAccessPassRepository passRepository;
    private final BookingRepository bookingRepository;
    private final AuditService auditService;

    public RetailLoungeServiceImpl(
            ConcessionStoreRepository storeRepository,
            DutyFreeProductRepository productRepository,
            DutyFreeOrderRepository orderRepository,
            AirportLoungeRepository loungeRepository,
            LoungeAccessPassRepository passRepository,
            BookingRepository bookingRepository,
            AuditService auditService) {
        this.storeRepository = storeRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.loungeRepository = loungeRepository;
        this.passRepository = passRepository;
        this.bookingRepository = bookingRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConcessionStoreDto> getStoresByAirport(Long airportId) {
        return storeRepository.findByAirportIdAndIsActiveTrue(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DutyFreeProductDto> getDutyFreeCatalog() {
        return productRepository.findByIsActiveTrue().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DutyFreeProductDto> getDutyFreeCatalogByCategory(ProductCategory category) {
        return productRepository.findByCategoryAndIsActiveTrue(category).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public DutyFreeOrderDto createDutyFreeOrder(CreateDutyFreeOrderRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        DutyFreeProduct product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("DutyFreeProduct", "id", request.getProductId()));

        if (!product.isActive() || product.getStockQuantity() < request.getQuantity()) {
            throw new BusinessRuleException("Product " + product.getProductName() + " is currently out of stock");
        }

        product.setStockQuantity(product.getStockQuantity() - request.getQuantity());
        productRepository.save(product);

        BigDecimal unitPrice = product.getDutyFreePrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        String orderRef = "DFO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        DutyFreeOrder order = new DutyFreeOrder(
                orderRef,
                booking,
                product,
                request.getQuantity(),
                unitPrice,
                totalPrice,
                request.getPickupType()
        );

        DutyFreeOrder saved = orderRepository.save(order);

        auditService.logAction(
                "CREATE_DUTY_FREE_ORDER",
                "DutyFreeOrder",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Pre-ordered " + product.getProductName() + " (qty " + request.getQuantity() + ") for PNR " + booking.getPnr(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DutyFreeOrderDto> getOrdersByBooking(Long bookingId) {
        return orderRepository.findByBookingId(bookingId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AirportLoungeDto> getLoungesByAirport(Long airportId) {
        return loungeRepository.findByAirportId(airportId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public LoungeAccessPassDto purchaseLoungePass(PurchaseLoungePassRequest request) {
        AirportLounge lounge = loungeRepository.findById(request.getLoungeId())
                .orElseThrow(() -> new ResourceNotFoundException("AirportLounge", "id", request.getLoungeId()));

        Booking booking = null;
        if (request.getBookingId() != null) {
            booking = bookingRepository.findById(request.getBookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));
        }

        String passNumber = "LNG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        LoungeAccessPass pass = new LoungeAccessPass(
                passNumber,
                lounge,
                booking,
                request.getPassengerName(),
                "PURCHASED_PASS",
                request.getValidDate()
        );

        LoungeAccessPass saved = passRepository.save(pass);

        auditService.logAction(
                "PURCHASE_LOUNGE_PASS",
                "LoungeAccessPass",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Purchased lounge pass " + passNumber + " for " + lounge.getLoungeName(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional
    public LoungeAccessPassDto checkInToLounge(String passNumber) {
        LoungeAccessPass pass = passRepository.findByPassNumber(passNumber)
                .orElseThrow(() -> new ResourceNotFoundException("LoungeAccessPass", "passNumber", passNumber));

        if (pass.isCheckedIn()) {
            throw new BusinessRuleException("Pass " + passNumber + " has already been used for entry");
        }

        pass.setCheckedIn(true);
        pass.setCheckedInAt(Instant.now());

        LoungeAccessPass saved = passRepository.save(pass);
        return toDto(saved);
    }

    private ConcessionStoreDto toDto(ConcessionStore s) {
        return new ConcessionStoreDto(
                s.getId(),
                s.getAirport().getId(),
                s.getAirport().getIataCode(),
                s.getStoreName(),
                s.getStoreCategory(),
                s.getTerminal(),
                s.getLocationGateRef(),
                s.getOpeningHours(),
                s.isActive()
        );
    }

    private DutyFreeProductDto toDto(DutyFreeProduct p) {
        BigDecimal savings = BigDecimal.ZERO;
        if (p.getRetailPrice().compareTo(BigDecimal.ZERO) > 0) {
            savings = p.getRetailPrice().subtract(p.getDutyFreePrice())
                    .divide(p.getRetailPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(1, RoundingMode.HALF_UP);
        }

        return new DutyFreeProductDto(
                p.getId(),
                p.getStore().getId(),
                p.getStore().getStoreName(),
                p.getSku(),
                p.getProductName(),
                p.getBrand(),
                p.getCategory(),
                p.getCategory().getDescription(),
                p.getRetailPrice(),
                p.getDutyFreePrice(),
                savings,
                p.getCurrency(),
                p.getStockQuantity(),
                p.isAllowGateDelivery(),
                p.isActive()
        );
    }

    private DutyFreeOrderDto toDto(DutyFreeOrder o) {
        return new DutyFreeOrderDto(
                o.getId(),
                o.getOrderReference(),
                o.getBooking().getId(),
                o.getBooking().getPnr(),
                o.getProduct().getId(),
                o.getProduct().getProductName(),
                o.getProduct().getBrand(),
                o.getQuantity(),
                o.getUnitPrice(),
                o.getTotalPrice(),
                o.getPickupType(),
                o.getOrderStatus(),
                o.getCreatedAt()
        );
    }

    private AirportLoungeDto toDto(AirportLounge l) {
        return new AirportLoungeDto(
                l.getId(),
                l.getAirport().getId(),
                l.getAirport().getIataCode(),
                l.getLoungeName(),
                l.getTerminal(),
                l.getTierAccessLevel(),
                l.getTierAccessLevel().getDescription(),
                l.getCapacity(),
                l.getWalkinDayPassPrice(),
                l.isHasShowers(),
                l.isHasNapPods(),
                l.isHasPrivateSuites(),
                l.isOpen24h()
        );
    }

    private LoungeAccessPassDto toDto(LoungeAccessPass p) {
        return new LoungeAccessPassDto(
                p.getId(),
                p.getPassNumber(),
                p.getLounge().getId(),
                p.getLounge().getLoungeName(),
                p.getLounge().getTerminal(),
                p.getBooking() != null ? p.getBooking().getId() : null,
                p.getPassengerName(),
                p.getPassType(),
                p.getValidDate(),
                p.isCheckedIn(),
                p.getCheckedInAt()
        );
    }
}
