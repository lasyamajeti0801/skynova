package com.airline.payment.service.impl;

import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.enums.BookingStatus;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.service.BookingService;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.payment.dto.ApplyCouponRequest;
import com.airline.payment.dto.ApplyCouponResponse;
import com.airline.payment.dto.InvoiceDto;
import com.airline.payment.dto.PaymentDto;
import com.airline.payment.dto.ProcessPaymentRequest;
import com.airline.payment.entity.Payment;
import com.airline.payment.enums.PaymentStatus;
import com.airline.payment.repository.PaymentRepository;
import com.airline.payment.service.CouponService;
import com.airline.payment.service.InvoiceService;
import com.airline.payment.service.PaymentProcessingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentProcessingServiceImpl implements PaymentProcessingService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final CouponService couponService;
    private final InvoiceService invoiceService;
    private final AuditService auditService;

    public PaymentProcessingServiceImpl(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            BookingService bookingService,
            CouponService couponService,
            InvoiceService invoiceService,
            AuditService auditService) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.couponService = couponService;
        this.invoiceService = invoiceService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public PaymentDto processPayment(ProcessPaymentRequest request) {
        // 1. Idempotency Key Check
        Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingPayment.isPresent()) {
            Payment p = existingPayment.get();
            if (p.getPaymentStatus() == PaymentStatus.COMPLETED) {
                return toPaymentDto(p, null);
            }
        }

        // 2. Lookup Booking
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot process payment for a cancelled booking");
        }

        BigDecimal payableAmount = booking.getTotalAmount();
        BigDecimal discountAmount = BigDecimal.ZERO;

        // 3. Apply Coupon if present
        if (request.getCouponCode() != null && !request.getCouponCode().trim().isEmpty()) {
            ApplyCouponResponse couponRes = couponService.validateAndApplyCoupon(
                    new ApplyCouponRequest(request.getCouponCode(), payableAmount));
            if (couponRes.isValid()) {
                discountAmount = couponRes.getDiscountAmount();
                payableAmount = couponRes.getRevisedTotalAmount();
                couponService.recordCouponUsage(request.getCouponCode());
            }
        }

        String paymentRef = UUID.randomUUID().toString();
        Payment payment = new Payment(
                booking,
                paymentRef,
                request.getPaymentMethod(),
                payableAmount,
                booking.getCurrency(),
                request.getIdempotencyKey()
        );

        // 4. Mock Payment Gateway Execution
        // (If card number ends in '0000', simulate card declined)
        boolean cardDeclined = request.getCardNumber() != null && request.getCardNumber().endsWith("0000");

        if (cardDeclined) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Transaction declined: Insufficient funds or card validation error");
            payment.setPaymentGatewayResponse("{\"status\": \"DECLINED\", \"code\": \"CARD_ERROR\"}");
            Payment savedFailed = paymentRepository.save(payment);
            return toPaymentDto(savedFailed, null);
        }

        String txnId = "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        payment.setPaymentStatus(PaymentStatus.COMPLETED);
        payment.setTransactionId(txnId);
        payment.setPaidAt(Instant.now());
        payment.setPaymentGatewayResponse("{\"status\": \"SUCCESS\", \"auth_code\": \"AUTH9988\"}");

        Payment savedPayment = paymentRepository.save(payment);

        // 5. Confirm Booking
        booking.setTotalAmount(payableAmount);
        bookingRepository.save(booking);
        bookingService.confirmBooking(booking.getPnr());

        // 6. Generate Fiscal Invoice
        String customerName = request.getCardholderName() != null ? request.getCardholderName() :
                (booking.getPassengers().isEmpty() ? booking.getContactEmail() : booking.getPassengers().get(0).getFullName());

        InvoiceDto invoice = invoiceService.generateInvoice(
                booking, savedPayment, customerName, request.getBillingAddress(), request.getTaxId(), discountAmount);

        // 7. Audit Logging
        auditService.logAction(
                "PROCESS_PAYMENT",
                "Payment",
                savedPayment.getId().toString(),
                null,
                "Processed payment $" + savedPayment.getAmount() + " for PNR " + booking.getPnr() + " (" + txnId + ")",
                null,
                null
        );

        return toPaymentDto(savedPayment, invoice.getInvoiceNumber());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDto getPaymentByReference(String paymentReference) {
        Payment payment = paymentRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "paymentReference", paymentReference));
        return toPaymentDto(payment, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDto getPaymentByBookingId(Long bookingId) {
        Payment payment = paymentRepository.findFirstByBookingIdAndPaymentStatus(bookingId, PaymentStatus.COMPLETED)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "bookingId", bookingId));
        return toPaymentDto(payment, null);
    }

    private PaymentDto toPaymentDto(Payment p, String invoiceNumber) {
        return new PaymentDto(
                p.getId(),
                p.getBooking().getId(),
                p.getBooking().getPnr(),
                p.getPaymentReference(),
                p.getPaymentMethod(),
                p.getPaymentStatus(),
                p.getAmount(),
                p.getCurrency(),
                p.getTransactionId(),
                p.getPaidAt(),
                invoiceNumber
        );
    }
}
