package com.airline.payment.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.BookingFlight;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.repository.BookingFlightRepository;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingService;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.payment.dto.RefundDto;
import com.airline.payment.dto.RefundRequest;
import com.airline.payment.entity.Payment;
import com.airline.payment.entity.Refund;
import com.airline.payment.enums.PaymentStatus;
import com.airline.payment.enums.RefundStatus;
import com.airline.payment.repository.PaymentRepository;
import com.airline.payment.repository.RefundRepository;
import com.airline.payment.service.RefundService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RefundServiceImpl implements RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingFlightRepository bookingFlightRepository;
    private final BookingService bookingService;
    private final AuditService auditService;

    public RefundServiceImpl(
            RefundRepository refundRepository,
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            BookingFlightRepository bookingFlightRepository,
            BookingService bookingService,
            AuditService auditService) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.bookingFlightRepository = bookingFlightRepository;
        this.bookingService = bookingService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public RefundDto processRefund(RefundRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        Payment payment = paymentRepository.findFirstByBookingIdAndPaymentStatus(
                booking.getId(), PaymentStatus.COMPLETED)
                .orElseThrow(() -> new BusinessRuleException("No completed payment found for booking " + booking.getPnr()));

        RefundDto quote = calculateRefundQuote(booking.getId());

        String refundRef = UUID.randomUUID().toString();
        Refund refund = new Refund(
                booking,
                payment,
                refundRef,
                quote.getOriginalAmount(),
                quote.getCancellationPenalty(),
                quote.getRefundAmount(),
                request.getReason()
        );
        refund.setRefundStatus(RefundStatus.PROCESSED);
        refund.setProcessedAt(Instant.now());

        Refund saved = refundRepository.save(refund);

        // Update payment status
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);

        // Cancel booking and release seats
        bookingService.cancelBooking(booking.getPnr(), "Refund processed: " + request.getReason());
        booking.setBookingStatus(BookingStatus.REFUNDED);
        bookingRepository.save(booking);

        auditService.logAction(
                "PROCESS_REFUND",
                "Refund",
                saved.getId().toString(),
                null,
                "Processed refund of $" + saved.getRefundAmount() + " (Fee: $" + saved.getCancellationPenalty() + ") for PNR " + booking.getPnr(),
                null,
                null
        );

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public RefundDto getRefundByReference(String refundReference) {
        Refund refund = refundRepository.findByRefundReference(refundReference)
                .orElseThrow(() -> new ResourceNotFoundException("Refund", "refundReference", refundReference));
        return toDto(refund);
    }

    @Override
    @Transactional(readOnly = true)
    public RefundDto calculateRefundQuote(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        Payment payment = paymentRepository.findFirstByBookingIdAndPaymentStatus(
                booking.getId(), PaymentStatus.COMPLETED)
                .orElseThrow(() -> new BusinessRuleException("No completed payment found for booking " + booking.getPnr()));

        List<BookingFlight> segments = bookingFlightRepository.findByBookingId(bookingId);

        // Find earliest scheduled departure
        Instant earliestDeparture = segments.stream()
                .map(s -> s.getFlight().getScheduledDepartureTime())
                .min(Instant::compareTo)
                .orElse(Instant.now());

        Duration duration = Duration.between(Instant.now(), earliestDeparture);
        long hoursUntilFlight = duration.toHours();

        BigDecimal originalAmount = payment.getAmount();
        BigDecimal penalty;

        if (hoursUntilFlight > 72) {
            // > 72 hours: 10% penalty
            penalty = originalAmount.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        } else if (hoursUntilFlight >= 24) {
            // 24 - 72 hours: 40% penalty
            penalty = originalAmount.multiply(new BigDecimal("0.40")).setScale(2, RoundingMode.HALF_UP);
        } else {
            // < 24 hours: 75% penalty (only partial government taxes refunded)
            penalty = originalAmount.multiply(new BigDecimal("0.75")).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal refundAmount = originalAmount.subtract(penalty).max(BigDecimal.ZERO);

        return new RefundDto(
                null,
                booking.getId(),
                booking.getPnr(),
                null,
                originalAmount,
                penalty,
                refundAmount,
                RefundStatus.REQUESTED,
                "Standard cancellation policy (" + hoursUntilFlight + " hours before flight)",
                null
        );
    }

    private RefundDto toDto(Refund r) {
        return new RefundDto(
                r.getId(),
                r.getBooking().getId(),
                r.getBooking().getPnr(),
                r.getRefundReference(),
                r.getOriginalAmount(),
                r.getCancellationPenalty(),
                r.getRefundAmount(),
                r.getRefundStatus(),
                r.getReason(),
                r.getProcessedAt()
        );
    }
}
