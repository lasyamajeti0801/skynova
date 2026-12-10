package com.airline.ancillary.service.impl;

import com.airline.ancillary.dto.AddAncillaryOrderRequest;
import com.airline.ancillary.dto.AncillaryItemDto;
import com.airline.ancillary.dto.BookingAncillaryOrderDto;
import com.airline.ancillary.dto.CarbonOffsetContributionDto;
import com.airline.ancillary.dto.InflightMealOptionDto;
import com.airline.ancillary.dto.WifiAccessPassDto;
import com.airline.ancillary.entity.AncillaryItem;
import com.airline.ancillary.entity.BookingAncillaryOrder;
import com.airline.ancillary.entity.CarbonOffsetContribution;
import com.airline.ancillary.entity.InflightMealOption;
import com.airline.ancillary.entity.WifiAccessPass;
import com.airline.ancillary.enums.AncillaryCategory;
import com.airline.ancillary.repository.AncillaryCatalogRepository;
import com.airline.ancillary.repository.BookingAncillaryOrderRepository;
import com.airline.ancillary.repository.CarbonOffsetContributionRepository;
import com.airline.ancillary.repository.InflightMealOptionRepository;
import com.airline.ancillary.repository.WifiAccessPassRepository;
import com.airline.ancillary.service.AncillaryService;
import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.Passenger;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.PassengerRepository;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class AncillaryServiceImpl implements AncillaryService {

    private final AncillaryCatalogRepository catalogRepository;
    private final BookingAncillaryOrderRepository orderRepository;
    private final InflightMealOptionRepository mealRepository;
    private final WifiAccessPassRepository wifiRepository;
    private final CarbonOffsetContributionRepository carbonRepository;
    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    public AncillaryServiceImpl(
            AncillaryCatalogRepository catalogRepository,
            BookingAncillaryOrderRepository orderRepository,
            InflightMealOptionRepository mealRepository,
            WifiAccessPassRepository wifiRepository,
            CarbonOffsetContributionRepository carbonRepository,
            BookingRepository bookingRepository,
            PassengerRepository passengerRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.catalogRepository = catalogRepository;
        this.orderRepository = orderRepository;
        this.mealRepository = mealRepository;
        this.wifiRepository = wifiRepository;
        this.carbonRepository = carbonRepository;
        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AncillaryItemDto> getCatalog() {
        return catalogRepository.findByIsActiveTrue().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AncillaryItemDto> getCatalogByCategory(AncillaryCategory category) {
        return catalogRepository.findByCategoryAndIsActiveTrue(category).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InflightMealOptionDto> getInflightMeals() {
        return mealRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public BookingAncillaryOrderDto addAncillaryOrder(AddAncillaryOrderRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        AncillaryItem item = catalogRepository.findById(request.getAncillaryItemId())
                .orElseThrow(() -> new ResourceNotFoundException("AncillaryItem", "id", request.getAncillaryItemId()));

        if (!item.isActive()) {
            throw new BusinessRuleException("Ancillary service " + item.getTitle() + " is currently unavailable");
        }

        Passenger passenger = null;
        if (request.getPassengerId() != null) {
            passenger = passengerRepository.findById(request.getPassengerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Passenger", "id", request.getPassengerId()));
        }

        Flight flight = null;
        if (request.getFlightId() != null) {
            flight = flightRepository.findById(request.getFlightId())
                    .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));
        }

        BigDecimal unitPrice = item.getPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        BookingAncillaryOrder order = new BookingAncillaryOrder(
                booking, item, passenger, flight, request.getQuantity(),
                unitPrice, totalPrice, request.getSpecialInstructions());

        BookingAncillaryOrder saved = orderRepository.save(order);

        auditService.logAction(
                "ADD_BOOKING_ANCILLARY",
                "BookingAncillaryOrder",
                saved.getId() != null ? saved.getId().toString() : "0",
                null,
                "Added " + item.getTitle() + " (qty " + request.getQuantity() + ") to booking PNR " + booking.getPnr(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingAncillaryOrderDto> getOrdersByBooking(Long bookingId) {
        return orderRepository.findByBookingId(bookingId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public WifiAccessPassDto issueWifiPass(Long bookingId, Long flightId, String planName) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        String code = "WIFI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        WifiAccessPass pass = new WifiAccessPass(
                code, booking, flight, planName != null ? planName : "In-Flight High Speed Wi-Fi",
                2, 25, true);

        WifiAccessPass saved = wifiRepository.save(pass);
        return toDto(saved);
    }

    @Override
    @Transactional
    public CarbonOffsetContributionDto contributeCarbonOffset(Long bookingId, Long flightId, BigDecimal co2Kg) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        // $0.024 per kg ($12 per 500kg CO2)
        BigDecimal ratePerKg = new BigDecimal("0.024");
        BigDecimal cost = co2Kg.multiply(ratePerKg).setScale(2, RoundingMode.HALF_UP);

        String certNumber = "SAF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        CarbonOffsetContribution contribution = new CarbonOffsetContribution(
                booking, flight, co2Kg, cost, new BigDecimal("0.80"), certNumber);

        CarbonOffsetContribution saved = carbonRepository.save(contribution);
        return toDto(saved);
    }

    private AncillaryItemDto toDto(AncillaryItem item) {
        return new AncillaryItemDto(
                item.getId(),
                item.getServiceCode(),
                item.getCategory(),
                item.getCategory().getDescription(),
                item.getTitle(),
                item.getDescription(),
                item.getPrice(),
                item.getCurrency(),
                item.getAvailableCabinClasses(),
                item.isActive()
        );
    }

    private BookingAncillaryOrderDto toDto(BookingAncillaryOrder o) {
        String passName = o.getPassenger() != null
                ? o.getPassenger().getFirstName() + " " + o.getPassenger().getLastName()
                : null;

        return new BookingAncillaryOrderDto(
                o.getId(),
                o.getBooking().getId(),
                o.getAncillaryItem().getId(),
                o.getAncillaryItem().getServiceCode(),
                o.getAncillaryItem().getTitle(),
                o.getAncillaryItem().getCategory(),
                o.getPassenger() != null ? o.getPassenger().getId() : null,
                passName,
                o.getFlight() != null ? o.getFlight().getId() : null,
                o.getQuantity(),
                o.getUnitPrice(),
                o.getTotalPrice(),
                o.getStatus(),
                o.getSpecialInstructions(),
                o.getCreatedAt()
        );
    }

    private InflightMealOptionDto toDto(InflightMealOption m) {
        return new InflightMealOptionDto(
                m.getId(),
                m.getAncillaryItem() != null ? m.getAncillaryItem().getId() : null,
                m.getMealCode(),
                m.getName(),
                m.getDietaryType(),
                m.getCalories(),
                m.getAllergens(),
                m.isHalalCertified(),
                m.isKosherCertified()
        );
    }

    private WifiAccessPassDto toDto(WifiAccessPass p) {
        return new WifiAccessPassDto(
                p.getId(),
                p.getAccessVoucherCode(),
                p.getBooking().getId(),
                p.getFlight().getId(),
                p.getFlight().getFlightNumber(),
                p.getPlanName(),
                p.getDeviceLimit(),
                p.getBandwidthMbps(),
                p.isUnlimitedStreaming(),
                p.getStatus(),
                p.getCreatedAt()
        );
    }

    private CarbonOffsetContributionDto toDto(CarbonOffsetContribution c) {
        return new CarbonOffsetContributionDto(
                c.getId(),
                c.getBooking().getId(),
                c.getFlight().getId(),
                c.getFlight().getFlightNumber(),
                c.getCo2KgOffset(),
                c.getContributionAmount(),
                c.getSafInvestmentShare(),
                c.getCertificateNumber(),
                c.getCreatedAt()
        );
    }
}
