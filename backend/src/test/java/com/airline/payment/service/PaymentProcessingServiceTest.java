package com.airline.payment.service;

import com.airline.audit.service.AuditService;
import com.airline.booking.dto.BookingDto;
import com.airline.booking.entity.Booking;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingService;
import com.airline.payment.dto.InvoiceDto;
import com.airline.payment.dto.PaymentDto;
import com.airline.payment.dto.ProcessPaymentRequest;
import com.airline.payment.entity.Payment;
import com.airline.payment.enums.InvoiceStatus;
import com.airline.payment.enums.PaymentMethod;
import com.airline.payment.enums.PaymentStatus;
import com.airline.payment.repository.PaymentRepository;
import com.airline.payment.service.impl.PaymentProcessingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentProcessingServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BookingService bookingService;
    @Mock
    private CouponService couponService;
    @Mock
    private InvoiceService invoiceService;
    @Mock
    private AuditService auditService;

    private PaymentProcessingService paymentService;

    private Booking booking;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentProcessingServiceImpl(
                paymentRepository,
                bookingRepository,
                bookingService,
                couponService,
                invoiceService,
                auditService
        );

        booking = new Booking();
        booking.setId(10L);
        booking.setPnr("SF1234");
        booking.setContactEmail("traveler@test.com");
        booking.setTotalAmount(new BigDecimal("500.00"));
        booking.setBookingStatus(BookingStatus.INITIATED);
        booking.setPassengers(Collections.emptyList());
    }

    @Test
    @DisplayName("Should successfully process payment, confirm booking, and generate invoice")
    void testProcessPayment_Success() {
        ProcessPaymentRequest request = new ProcessPaymentRequest(
                10L, PaymentMethod.CREDIT_CARD, "IDEMP-9988", null, "123 Main St", null,
                "4111222233334444", "12/28", "123", "John Doe"
        );

        when(paymentRepository.findByIdempotencyKey("IDEMP-9988")).thenReturn(Optional.empty());
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(100L);
            return p;
        });

        InvoiceDto invoiceDto = new InvoiceDto();
        invoiceDto.setInvoiceNumber("INV-2026-00001");
        invoiceDto.setInvoiceStatus(InvoiceStatus.PAID);
        when(invoiceService.generateInvoice(any(), any(), any(), any(), any(), any())).thenReturn(invoiceDto);

        PaymentDto result = paymentService.processPayment(request);

        assertNotNull(result);
        assertEquals(PaymentStatus.COMPLETED, result.getPaymentStatus());
        assertEquals("SF1234", result.getPnr());
        assertEquals("INV-2026-00001", result.getInvoiceNumber());
        verify(bookingService).confirmBooking("SF1234");
    }

    @Test
    @DisplayName("Should return existing payment when idempotency key was already completed")
    void testProcessPayment_IdempotentReturn() {
        Payment existing = new Payment(booking, "ref-existing", PaymentMethod.CREDIT_CARD,
                new BigDecimal("500.00"), "USD", "IDEMP-DUPLICATE");
        existing.setId(200L);
        existing.setPaymentStatus(PaymentStatus.COMPLETED);
        existing.setTransactionId("TXN-ALREADY-CHARGED");
        existing.setPaidAt(Instant.now());

        when(paymentRepository.findByIdempotencyKey("IDEMP-DUPLICATE")).thenReturn(Optional.of(existing));

        ProcessPaymentRequest request = new ProcessPaymentRequest(
                10L, PaymentMethod.CREDIT_CARD, "IDEMP-DUPLICATE", null, null, null,
                "4111222233334444", "12/28", "123", "John Doe"
        );

        PaymentDto result = paymentService.processPayment(request);

        assertNotNull(result);
        assertEquals(PaymentStatus.COMPLETED, result.getPaymentStatus());
        assertEquals("TXN-ALREADY-CHARGED", result.getTransactionId());
    }

    @Test
    @DisplayName("Should fail payment and record failure reason when test card declines")
    void testProcessPayment_CardDeclined() {
        ProcessPaymentRequest request = new ProcessPaymentRequest(
                10L, PaymentMethod.CREDIT_CARD, "IDEMP-FAIL", null, null, null,
                "4000000000000000", "12/28", "123", "Declined Card"
        );

        when(paymentRepository.findByIdempotencyKey("IDEMP-FAIL")).thenReturn(Optional.empty());
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentDto result = paymentService.processPayment(request);

        assertNotNull(result);
        assertEquals(PaymentStatus.FAILED, result.getPaymentStatus());
    }
}
