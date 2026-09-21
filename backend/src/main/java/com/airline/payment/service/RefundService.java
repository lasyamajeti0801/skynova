package com.airline.payment.service;

import com.airline.payment.dto.RefundDto;
import com.airline.payment.dto.RefundRequest;

public interface RefundService {

    RefundDto processRefund(RefundRequest request);

    RefundDto getRefundByReference(String refundReference);

    RefundDto calculateRefundQuote(Long bookingId);
}
