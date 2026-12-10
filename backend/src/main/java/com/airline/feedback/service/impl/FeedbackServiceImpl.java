package com.airline.feedback.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ConflictException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.feedback.dto.AviationNpsSummaryDto;
import com.airline.feedback.dto.CustomerReviewDto;
import com.airline.feedback.dto.FlightRatingSummaryDto;
import com.airline.feedback.dto.SubmitReviewRequest;
import com.airline.feedback.entity.CustomerReview;
import com.airline.feedback.repository.CustomerReviewRepository;
import com.airline.feedback.service.FeedbackService;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private final CustomerReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public FeedbackServiceImpl(
            CustomerReviewRepository reviewRepository,
            BookingRepository bookingRepository,
            FlightRepository flightRepository,
            UserRepository userRepository,
            AuditService auditService) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public CustomerReviewDto submitReview(SubmitReviewRequest request, Long userId) {
        if (reviewRepository.existsByBookingIdAndFlightId(request.getBookingId(), request.getFlightId())) {
            throw new ConflictException("A customer review has already been submitted for this flight sector");
        }

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        User user = null;
        if (userId != null) {
            user = userRepository.findById(userId).orElse(null);
        }

        CustomerReview review = new CustomerReview(
                booking,
                flight,
                user,
                request.getPassengerName().trim(),
                request.getOverallRating(),
                request.getCleanlinessRating(),
                request.getCrewServiceRating(),
                request.getPunctualityRating(),
                request.getCateringRating(),
                request.getNpsScore(),
                request.getReviewTitle(),
                request.getComment()
        );

        CustomerReview saved = reviewRepository.save(review);

        auditService.logAction(
                "SUBMIT_FEEDBACK",
                "CustomerReview",
                saved.getId().toString(),
                null,
                "Submitted " + saved.getOverallRating() + "-star review (NPS " + saved.getNpsScore() + ") for flight " + flight.getFlightNumber(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerReviewDto> getReviewsByFlight(Long flightId) {
        return reviewRepository.findByFlightIdOrderByCreatedAtDesc(flightId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FlightRatingSummaryDto getFlightRatingSummary(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", flightId));

        List<CustomerReview> list = reviewRepository.findByFlightIdOrderByCreatedAtDesc(flightId);
        if (list.isEmpty()) {
            return new FlightRatingSummaryDto(
                    flight.getId(), flight.getFlightNumber(), 0,
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        double avgOverall = list.stream().mapToInt(CustomerReview::getOverallRating).average().orElse(0.0);
        double avgClean = list.stream().mapToInt(CustomerReview::getCleanlinessRating).average().orElse(0.0);
        double avgCrew = list.stream().mapToInt(CustomerReview::getCrewServiceRating).average().orElse(0.0);
        double avgPunct = list.stream().mapToInt(CustomerReview::getPunctualityRating).average().orElse(0.0);
        double avgFood = list.stream().mapToInt(CustomerReview::getCateringRating).average().orElse(0.0);

        return new FlightRatingSummaryDto(
                flight.getId(),
                flight.getFlightNumber(),
                list.size(),
                BigDecimal.valueOf(avgOverall).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(avgClean).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(avgCrew).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(avgPunct).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(avgFood).setScale(2, RoundingMode.HALF_UP)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AviationNpsSummaryDto getAirlineNpsSummary() {
        long promoters = reviewRepository.countPromoters();
        long passives = reviewRepository.countPassives();
        long detractors = reviewRepository.countDetractors();
        long total = promoters + passives + detractors;

        if (total == 0) {
            return new AviationNpsSummaryDto(0, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        BigDecimal promoterPct = BigDecimal.valueOf(promoters)
                .multiply(new BigDecimal("100.00"))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        BigDecimal detractorPct = BigDecimal.valueOf(detractors)
                .multiply(new BigDecimal("100.00"))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        BigDecimal nps = promoterPct.subtract(detractorPct).setScale(2, RoundingMode.HALF_UP);

        return new AviationNpsSummaryDto(
                total,
                promoters,
                passives,
                detractors,
                promoterPct,
                detractorPct,
                nps
        );
    }

    private CustomerReviewDto toDto(CustomerReview r) {
        return new CustomerReviewDto(
                r.getId(),
                r.getBooking().getId(),
                r.getBooking().getPnr(),
                r.getFlight().getId(),
                r.getFlight().getFlightNumber(),
                r.getUser() != null ? r.getUser().getId() : null,
                r.getPassengerName(),
                r.getOverallRating(),
                r.getCleanlinessRating(),
                r.getCrewServiceRating(),
                r.getPunctualityRating(),
                r.getCateringRating(),
                r.getNpsScore(),
                r.getReviewTitle(),
                r.getComment(),
                r.isVerifiedFlight(),
                r.getCreatedAt()
        );
    }
}
