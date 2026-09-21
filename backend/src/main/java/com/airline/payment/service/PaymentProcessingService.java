package com.airline.payment.service;

import com.airline.payment.dto.PaymentDto;
import com.airline.payment.dto.ProcessPaymentRequest;

public interface PaymentProcessingService {

    PaymentDto processPayment(ProcessPaymentRequest request);

    PaymentDto getPaymentByReference(String paymentReference);

    PaymentDto getPaymentByBookingId(Long bookingId);
}
