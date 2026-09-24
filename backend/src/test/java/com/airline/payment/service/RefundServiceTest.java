package com.airline.payment.service;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.entity.BookingFlight;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.repository.BookingFlightRepository;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingService;
import com.airline.flight.entity.Flight;
import com.airline.payment.dto.RefundDto;
import com.airline.payment.dto.RefundRequest;
import com.airline.payment.entity.Payment;
import com.airline.payment.entity.Refund;
import com.airline.payment.enums.PaymentStatus;
import com.airline.payment.enums.RefundStatus;
import com.airline.payment.repository.PaymentRepository;
import com.airline.payment.repository.RefundRepository;
import com.airline.payment.service.impl.RefundServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    @Mock
    private RefundRepository refundRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BookingFlightRepository bookingFlightRepository;
    @Mock
    private BookingService bookingService;
    @Mock
    private AuditService auditService;

    private RefundService refundService;

    private Booking booking;
    private Payment payment;
    private Flight flight;

    @BeforeEach
    void setUp() {
        refundService = new RefundServiceImpl(
                refundRepository,
                paymentRepository,
                bookingRepository,
                bookingFlightRepository,
                bookingService,
                auditService
        );

        booking = new Booking();
        booking.setId(10L);
        booking.setPnr("SF5566");
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        payment = new Payment();
        payment.setId(20L);
        payment.setAmount(new BigDecimal("1000.00"));
        payment.setPaymentStatus(PaymentStatus.COMPLETED);

        flight = new Flight();
        flight.setScheduledDepartureTime(Instant.now().plus(5, ChronoUnit.DAYS)); // > 72 hrs

        BookingFlight bf = new BookingFlight();
        bf.setFlight(flight);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(paymentRepository.findFirstByBookingIdAndPaymentStatus(10L, PaymentStatus.COMPLETED))
                .thenReturn(Optional.of(payment));
        when(bookingFlightRepository.findByBookingId(10L)).thenReturn(List.of(bf));
    }

    @Test
    @DisplayName("Should quote 90% refund and 10% penalty when cancelled > 72 hours prior to flight")
    void testCalculateRefundQuote_Over72Hours() {
        RefundDto quote = refundService.calculateRefundQuote(10L);

        assertNotNull(quote);
        assertEquals(new BigDecimal("1000.00"), quote.getOriginalAmount());
        assertEquals(new BigDecimal("100.00"), quote.getCancellationPenalty());
        assertEquals(new BigDecimal("900.00"), quote.getRefundAmount());
    }

    @Test
    @DisplayName("Should process refund and transition payment and booking states")
    void testProcessRefund_Success() {
        when(refundRepository.save(any(Refund.class))).thenAnswer(inv -> {
            Refund r = inv.getArgument(0);
            r.setId(500L);
            return r;
        });

        RefundRequest request = new RefundRequest(10L, "Travel plans changed");
        RefundDto result = refundService.processRefund(request);

        assertNotNull(result);
        assertEquals(RefundStatus.PROCESSED, result.getRefundStatus());
        assertEquals(new BigDecimal("900.00"), result.getRefundAmount());
        assertEquals(PaymentStatus.REFUNDED, payment.getPaymentStatus());
        verify(bookingService).cancelBooking(any(), any());
    }
}
